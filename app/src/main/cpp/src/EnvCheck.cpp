#include "../inc/EnvCheck.h"
#include <android/log.h>

#define TAG "EnvCheck"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* /* reserved */) {
    LOGI("JNI_OnLoad called");
    JNIEnv* env = nullptr;
    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        LOGE("Failed to get JNI env");
        return JNI_ERR;
    }
    LOGI("JNI_OnLoad successful");
    return JNI_VERSION_1_6;
}

// 实现 popen 方法
JNIEXPORT jstring JNICALL
Java_com_example_wxtest_Util_NativeEngine_popen(JNIEnv *env, jobject /* obj */, jstring command) {
    const char *cmd = env->GetStringUTFChars(command, nullptr);
    char buffer[128];
    FILE *pipe = popen(cmd, "r");
    if (!pipe) {
        env->ReleaseStringUTFChars(command, cmd);
        return env->NewStringUTF("Error opening pipe");
    }

    // 读取命令输出
    std::string result;
    while (fgets(buffer, sizeof(buffer), pipe) != NULL) {
        result += buffer;
    }

    pclose(pipe);
    env->ReleaseStringUTFChars(command, cmd);
    return env->NewStringUTF(result.c_str());
}

// 实现 open 方法
JNIEXPORT jint JNICALL
Java_com_example_wxtest_Util_NativeEngine_open(JNIEnv *env, jobject /* obj */, jstring path, jint flags) {
    const char *filePath = env->GetStringUTFChars(path, nullptr);
    int fd = open(filePath, flags);
    env->ReleaseStringUTFChars(path, filePath);
    return fd;
}
JNIEXPORT void JNICALL
Java_com_example_wxtest_Util_NativeEngine_startDetect(JNIEnv *env, jclass /* clazz */, jobject callback) {
    NativeDetector::getInstance()->startDetect(env, callback);
}

JNIEXPORT void JNICALL
Java_com_example_wxtest_Util_NativeEngine_stopDetect(JNIEnv *, jclass) {
    NativeDetector::getInstance()->cleanup();
}

 // 实现 MainActivity 中的 stringFromJNI 方法
JNIEXPORT jstring JNICALL
Java_com_example_wxtest_MainActivity_stringFromJNI(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF("Native库加载成功！EnvCheck库已正常工作。");
}

}