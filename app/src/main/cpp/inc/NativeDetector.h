#ifndef NATIVEDETECTOR_H
#define NATIVEDETECTOR_H

#include <jni.h>
#include <vector>
#include <memory>
#include "../inc/EnvDetector.h"

class NativeDetector {
public:
    static NativeDetector* getInstance();
    void startDetect(JNIEnv* env, jobject callback);
    void cleanup();

private:
    NativeDetector();
    ~NativeDetector();

    void detect();
    void initDetectors();
    JNIEnv* getEnv();

    static NativeDetector* instance;
    std::vector<std::unique_ptr<IDetector>> detectors;

    JavaVM* javaVM;
    jobject globalCallback;
};

#endif