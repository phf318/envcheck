#ifndef ENVDETECTOR_H
#define ENVDETECTOR_H

#include <jni.h>
#include <string>
#include <pthread.h>
#include "utils/IDetector.h"
#include "utils/DetectorUtils.h"
#include "utils/LogUtils.h"
#include "utils/SyscallUtils.h"
#include "utils/StringUtils.h"
#include "utils/allheader.h"

class EnvDetector : public IDetector {
private:
    static const std::string CHECK_ENV;

    JavaVM* javaVM;
    jobject globalCallback;
    volatile bool isRunning;
    pthread_t threadId;

    // 检测状态标志
    bool isPathCheckReported;
    bool isMapsCheckReported;
    bool isProcessCheckReported;
    bool isKernelCheckReported;

    // 线程相关
    static void* threadFunction(void* arg);
    void cleanup();
    void resetDetectionState();

    // 具体检测方法
    void detectPathExistence(JNIEnv* env);    
    void detectTmpInMaps(JNIEnv* env);        // 检测框架
    void checkkernel(JNIEnv* env);            
    void checkProcess(JNIEnv* env);           // 检测可疑进程

public:
    EnvDetector();
    ~EnvDetector() override;

    void detect(JNIEnv* env, jobject callback) override;
    void stop();
};

#endif // ENVDETECTOR_H