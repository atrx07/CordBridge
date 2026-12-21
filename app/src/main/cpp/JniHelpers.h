#pragma once

#include <jni.h>
#include <android/log.h>

#include <string>

#define LOG_TAG "AtrxDiscordBridge"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

jstring toJString(JNIEnv* env, const std::string& value);
std::string fromJString(JNIEnv* env, jstring value);
