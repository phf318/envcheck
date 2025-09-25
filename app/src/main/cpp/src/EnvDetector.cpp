#define NEED_PRCTL
#define NEED_SYSCALL
#include "../inc/EnvDetector.h"
#include <errno.h>
#include <string.h>
#include <sys/prctl.h>
#include <dirent.h>
#include <unistd.h>

const std::string EnvDetector::CHECK_ENV = "env_check";

EnvDetector::EnvDetector()
        : javaVM(nullptr), globalCallback(nullptr), isRunning(false),
          isPathCheckReported(false), isMapsCheckReported(false), 
          isProcessCheckReported(false), isKernelCheckReported(false) {
}

EnvDetector::~EnvDetector() {
    stop();
}

void EnvDetector::detect(JNIEnv* env, jobject callback) {
    try {
        if (isRunning) {
            LOGD("Detection already running");
            return;
        }

        if (!env || !callback) {
            LOGE("Invalid parameters: env or callback is null");
            return;
        }

        // 获取JavaVM
        if (env->GetJavaVM(&javaVM) != JNI_OK) {
            LOGE("Failed to get JavaVM");
            return;
        }

        // 创建全局引用
        globalCallback = env->NewGlobalRef(callback);
        if (!globalCallback) {
            LOGE("Failed to create global reference");
            return;
        }

        // 创建检测线程
        isRunning = true;
        int result = pthread_create(&threadId, nullptr, threadFunction, this);
        if (result != 0) {
            LOGE("Failed to create thread: %s", strerror(result));
            cleanup();
            return;
        }
    } catch (const std::exception& e) {
        LOGE("Exception in detect: %s", e.what());
        cleanup();
    } catch (...) {
        LOGE("Unknown exception in detect");
        cleanup();
    }
}

void* EnvDetector::threadFunction(void* arg) {
    EnvDetector* detector = static_cast<EnvDetector*>(arg);

    prctl(PR_SET_NAME, "WXTESTmsc");

    JNIEnv* env = nullptr;
    JavaVMAttachArgs args;
    args.version = JNI_VERSION_1_6;
    args.name = "EnvDetector";
    args.group = nullptr;

    if (detector->javaVM->AttachCurrentThread(&env, &args) != JNI_OK || !env) {
        LOGE("Failed to attach thread to JVM");
        return nullptr;
    }

    // 执行一次性检测
    try {
        LOGD("Starting detection checks");
        
        // 执行所有检测项（一次性执行）
        if (!detector->isPathCheckReported) {
            detector->detectPathExistence(env);  // 检测虚拟机环境
        }
        
        if (!detector->isMapsCheckReported) {
            detector->detectTmpInMaps(env);      // 检测Hook框架
        }
        
        // 执行新增的检测项
        if (!detector->isKernelCheckReported) {
            detector->checkkernel(env);              // 检测SELinux状态
        }
        
        if (!detector->isProcessCheckReported) {
            detector->checkProcess(env);             // 检测可疑进程
        }
        
        LOGD("All detection checks completed");
        
    } catch (const std::exception& e) {
        LOGE("Exception in detection: %s", e.what());
    } catch (...) {
        LOGE("Unknown exception in detection");
    }
    
    // 标记检测完成
    detector->isRunning = false;

    detector->javaVM->DetachCurrentThread();
    return nullptr;
}


void EnvDetector::detectTmpInMaps(JNIEnv* env) {
    try {
#if defined(__aarch64__)
        const long SYSCALL_OPENAT = 56;
        const long SYSCALL_READ = 63;
        const long SYSCALL_CLOSE = 57;
#elif defined(__arm__)
        const long SYSCALL_OPENAT = 322;
        const long SYSCALL_READ = 3;
        const long SYSCALL_CLOSE = 6;
        #elif defined(__x86_64__)
        const long SYSCALL_OPENAT = 257;
        const long SYSCALL_READ = 0;
        const long SYSCALL_CLOSE = 3;
        #elif defined(__i386__)
        const long SYSCALL_OPENAT = 295;
        const long SYSCALL_READ = 3;
        const long SYSCALL_CLOSE = 6;
#endif

        int fd = utils::SyscallUtils::syscall(SYSCALL_OPENAT, AT_FDCWD, (long)"/proc/self/maps", O_RDONLY);
        if (fd < 0) {
            LOGE("Failed to open maps: %s", strerror(errno));
            return;
        }

        char buffer[4096];
        std::string content;
        std::map<std::string, std::vector<std::string>> hookFeatures;

        // Hook框架特征
        const std::vector<std::pair<std::string, std::string>> signatures = {
                {"Frida", "frida"},
                {"Frida", "gadget"},
                {"Frida", "gum-js-loop"},
                {"Xposed", "XposedBridge"},
                {"Xposed", "xposed"},
                {"Substrate", "substrate"},
                {"Substrate", "cynject"},
                {"Other", "/data/local/tmp"},
                {"Other", "libriru"},      // Riru框架
                {"Other", "libsandhook"},  // SandHook框架
                {"Other", "epic"},         // Epic框架
                {"Other", "edxposed"},     // EdXposed框架
                {"Other", "taichi"},       // 太极框架
                {"LSPosed", "lspd"},       // LSPosed框架
                {"Dexposed", "dexposed"},  // DexPosed框架
                {"YAHFA", "libyahfa"},     // YAHFA框架
                {"Pine", "libpine"},       // Pine框架
                {"Dobby", "libdobby"},     // Dobby框架
                {"Shadow","libhookProxy"},
                {"Shadow","libshadow"}
        };

        // 读取文件内容
        while (true) {
            long bytes = utils::SyscallUtils::syscall(SYSCALL_READ, fd, (long)buffer, sizeof(buffer));
            if (bytes <= 0) break;

            content.append(buffer, bytes);

            size_t pos = 0;
            std::string remaining = content;
            while ((pos = remaining.find('\n')) != std::string::npos) {
                std::string line = remaining.substr(0, pos);
                remaining = remaining.substr(pos + 1);

                for (const auto& sig : signatures) {
                    // 使用多种方法检测特征
                    if (utils::StringUtils::containsSafe(line, sig.second)) {
                        hookFeatures[sig.first].push_back(line);
                    }
                }
            }
            content = remaining;
        }

        utils::SyscallUtils::syscall(SYSCALL_CLOSE, fd);

        // 报告发现的hook特征
        if (!hookFeatures.empty()) {
            std::string detail;

            for (const auto& feature : hookFeatures) {
                detail += "=== " + feature.first + " Framework ===\n";
                for (const auto& line : feature.second) {
                    detail += line + "\n";
                }
                detail += "\n";
            }

            DetectorUtils::reportWarning(env, globalCallback,
                                         "checkMaps_native",
                                         DetectorUtils::LEVEL_HIGH,
                                         detail);
            isMapsCheckReported = true;
        }

    } catch (const std::exception& e) {
        LOGE("Exception in detectTmpInMaps: %s", e.what());
    } catch (...) {
        LOGE("Unknown exception in detectTmpInMaps");
    }
}

void EnvDetector::cleanup() {
    isRunning = false;

    if (javaVM && globalCallback) {
        JNIEnv* env = nullptr;
        if (javaVM->AttachCurrentThread(&env, nullptr) == JNI_OK && env) {
            env->DeleteGlobalRef(globalCallback);
            javaVM->DetachCurrentThread();
        }
    }

    globalCallback = nullptr;
    javaVM = nullptr;
    resetDetectionState();
}

void EnvDetector::resetDetectionState() {
    isPathCheckReported = false;
    isMapsCheckReported = false;
    isProcessCheckReported = false;
    isKernelCheckReported = false;
}

void EnvDetector::stop() {
    if (!isRunning) {
        return;
    }

    try {
        isRunning = false;
        if (pthread_join(threadId, nullptr) != 0) {
            LOGE("Failed to join thread: %s", strerror(errno));
        }
        cleanup();
    } catch (const std::exception& e) {
        LOGE("Exception in stop: %s", e.what());
    } catch (...) {
        LOGE("Unknown exception in stop");
    }
}

void EnvDetector::checkProcess(JNIEnv* env) {
    LOGD("========== 开始进程检测 ==========");
    try {
        // 可疑进程名列表
        const std::vector<std::string> suspiciousProcesses = {
            "frida", "gdb", "gadget", "lldb", "jadx", "jdb", "magisk",
            "substrate", "fridaserver", "debuggerd",
            "debug", "dexdump", "dumpdex", "dump", "burp", "proxy",
            "charles", "fiddler", "wireshark", "tcpdump", "apktool",
            "drozer", "inspeckage", "xposed", "epic", "virtualxposed"
        };

        std::vector<std::string> foundProcesses;

        // 方法1: 通过读取/proc目录检测进程 (改进版)
        LOGD("开始检查/proc目录中的进程");
        int checkedProcessCount = 0;
        int validProcessCount = 0;
        
        DIR* procDir = opendir("/proc");
        if (!procDir) {
            LOGE("无法打开/proc目录: %s", strerror(errno));
            return;
        }
        
        LOGD("成功打开/proc目录");
        struct dirent* entry;
        while ((entry = readdir(procDir)) != nullptr) {
            // 过滤进程目录：只处理数字命名的目录
            if (entry->d_type != DT_DIR) continue;
            if (atoi(entry->d_name) == 0) continue;  // 跳过非数字目录
            
            checkedProcessCount++;
            
            // 构建comm文件路径
            char commPath[256];
            snprintf(commPath, sizeof(commPath), "/proc/%s/comm", entry->d_name);
            
            // 读取进程名称
            char processName[128] = {0};
            int fd = open(commPath, O_RDONLY);
            if (fd >= 0) {
                ssize_t bytes = read(fd, processName, sizeof(processName) - 1);
                close(fd);
                
                if (bytes > 0) {
                    validProcessCount++;
                    
                    // 移除换行符
                    char* newline = strchr(processName, '\n');
                    if (newline) *newline = '\0';
                    
                    // 检查是否包含可疑进程名
                    bool isSuspicious = false;
                    std::string matchedPattern;
                    std::string procNameStr(processName);
                    
                    for (const auto& suspicious : suspiciousProcesses) {
                        if (utils::StringUtils::containsSafe(procNameStr, suspicious)) {
                            isSuspicious = true;
                            matchedPattern = suspicious;
                            break;
                        }
                    }
                    
                    if (isSuspicious) {
                        LOGW("🚨 发现可疑进程! PID:%s 进程名:[%s] 匹配模式:[%s]", 
                             entry->d_name, processName, matchedPattern.c_str());
                        foundProcesses.push_back("可疑进程 PID:" + std::string(entry->d_name) + 
                                               " 名称:" + procNameStr + " (匹配:" + matchedPattern + ")");
                    } else {
                        LOGD("正常进程 PID:%s 进程名:%s", entry->d_name, processName);
                    }
                } else {
                    LOGD("进程 PID:%s comm文件读取失败", entry->d_name);
                }
            } else {
                LOGD("无法打开进程 PID:%s 的comm文件", entry->d_name);
            }
        }
        
        closedir(procDir);
        LOGD("进程检查完成: 扫描了%d个进程目录，成功读取了%d个进程信息", checkedProcessCount, validProcessCount);

        // 报告检测结果
        if (!foundProcesses.empty()) {
            LOGW("发现%d个可疑进程，准备报告", (int)foundProcesses.size());
            std::string detail = "检测到可疑进程:\n";
            for (const auto& proc : foundProcesses) {
                detail += proc + "\n";
                LOGD("添加到报告: %s", proc.c_str());
            }

            LOGD("开始报告进程检测警告");
            DetectorUtils::reportWarning(env, globalCallback,
                                       "checkProcess_native",
                                       DetectorUtils::LEVEL_HIGH,
                                       detail);
            isProcessCheckReported = true;
            LOGD("进程检测警告报告完成");
        } else {
            LOGD("未发现可疑进程");
            isProcessCheckReported = true;
        }

    } catch (const std::exception& e) {
        LOGE("Exception in checkProcess: %s", e.what());
        isProcessCheckReported = true; // 即使出错也标记为已报告
    } catch (...) {
        LOGE("Unknown exception in checkProcess");
        isProcessCheckReported = true; // 即使出错也标记为已报告
    }
    LOGD("========== 进程检测结束 ==========");
}

void EnvDetector::checkkernel(JNIEnv* env){
    try {
#if defined(__aarch64__)
        const long SYSCALL_OPENAT = 56;
        const long SYSCALL_READ = 63;
        const long SYSCALL_CLOSE = 57;
#elif defined(__arm__)
        const long SYSCALL_OPENAT = 322;
        const long SYSCALL_READ = 3;
        const long SYSCALL_CLOSE = 6;
#elif defined(__x86_64__)
        const long SYSCALL_OPENAT = 257;
        const long SYSCALL_READ = 0;
        const long SYSCALL_CLOSE = 3;
#elif defined(__i386__)
        const long SYSCALL_OPENAT = 295;
        const long SYSCALL_READ = 3;
        const long SYSCALL_CLOSE = 6;
#endif

        // 打开 selinux enforce 文件
        int fd = utils::SyscallUtils::syscall(SYSCALL_OPENAT, AT_FDCWD, (long)"/sys/fs/selinux/enforce", O_RDONLY);
        if (fd < 0) {
            LOGE("Failed to open selinux enforce: %s", strerror(errno));
            return;
        }

        // 读取文件内容
        char buffer[2];  // 只需要读取一个字符和结束符
        long bytes = utils::SyscallUtils::syscall(SYSCALL_READ, fd, (long)buffer, sizeof(buffer));
        
        // 关闭文件
        utils::SyscallUtils::syscall(SYSCALL_CLOSE, fd);

        if (bytes > 0) {
            // 解析SELinux状态
            int selinuxStatus = buffer[0] - '0';  
            std::string status;
            std::string detail;
            
            switch(selinuxStatus) {
                case 0:
                    status = "Permissive";
                    detail = "SELinux处于Permissive模式，这可能表明系统安全性被降低";
                    break;
                case 1:
                    status = "Enforcing";
                    detail = "SELinux处于Enforcing模式，系统安全性正常";
                    break;
                default:
                    status = "status unknown";
                    detail = "无法确定SELinux状态，返回值: " + std::to_string(selinuxStatus);
            }

            DetectorUtils::reportWarning(env, globalCallback,
                "checkSelinux_native",
                DetectorUtils::LEVEL_MEDIUM,
                detail);
            isKernelCheckReported = true;
        }

    } catch (const std::exception& e) {
        LOGE("Exception in checkSelinux: %s", e.what());
    } catch (...) {
        LOGE("Unknown exception in checkSelinux");
    }
}

void EnvDetector::detectPathExistence(JNIEnv* env) {
    try {
        // 虚拟机环境检测路径
        const std::vector<std::string> suspiciousPaths = {
            "/system/lib/libnoxd.so",
            "/system/bin/nox",
            "/system/bin/windroyed",
            "/system/lib/libvboxguest.so",
            "/system/bin/microvirt-prop",
            "/system/lib/vboxguest.ko",
            "/system/lib/vboxsf.ko",
            "/system/bin/androVM-prop",
            "/data/data/com.android.shell/su",
            "/system/xbin/su",
            "/data/local/tmp/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        };

        std::vector<std::string> foundPaths;
        
        for (const auto& path : suspiciousPaths) {
            int fd = open(path.c_str(), O_RDONLY);
            if (fd >= 0) {
                foundPaths.push_back(path);
                close(fd);
            }
        }

        if (!foundPaths.empty()) {
            std::string detail = "Found suspicious paths:\n";
            for (const auto& path : foundPaths) {
                detail += path + "\n";
            }

            DetectorUtils::reportWarning(env, globalCallback,
                                       "checkPathExistence_native",
                                       DetectorUtils::LEVEL_HIGH,
                                       detail);
            isPathCheckReported = true;
        }

    } catch (const std::exception& e) {
        LOGE("Exception in detectPathExistence: %s", e.what());
    } catch (...) {
        LOGE("Unknown exception in detectPathExistence");
    }
}