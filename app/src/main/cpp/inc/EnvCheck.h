#ifndef ENVCHECK_H
#define ENVCHECK_H

#include <jni.h>
#include <string>
#include <cstring>
#include <stdio.h>
#include <fcntl.h>
#include "../inc/NativeDetector.h"
#ifdef __cplusplus
extern "C" {
#endif

JNIEXPORT jstring JNICALL
Java_com_example_wxtest_Util_NativeEngine_popen(JNIEnv *env, jobject /* obj */, jstring command);
JNIEXPORT jint JNICALL
Java_com_example_wxtest_Util_NativeEngine_open(JNIEnv *env, jobject /* obj */, jstring path, jint flags);
JNIEXPORT void JNICALL
Java_com_example_wxtest_Util_NativeEngine_startDetect(JNIEnv *env, jclass /* clazz */, jobject callback);
JNIEXPORT void JNICALL
Java_com_example_wxtest_Util_NativeEngine_stopDetect(JNIEnv *env, jclass /* clazz */);
JNIEXPORT jstring JNICALL
Java_com_example_wxtest_MainActivity_stringFromJNI(JNIEnv *env, jobject /* this */);
#ifdef __cplusplus
}
#endif

#endif // ENVCHECK_H