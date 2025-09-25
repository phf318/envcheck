#ifndef IDETECTOR_H
#define IDETECTOR_H

#include <jni.h>

class IDetector {
public:
    virtual ~IDetector() = default;
    virtual void detect(JNIEnv* env, jobject callback) = 0;
};

#endif // IDETECTOR_H
