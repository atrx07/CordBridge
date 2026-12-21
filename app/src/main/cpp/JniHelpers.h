#pragma once

#include <jni.h>

#include <string>

jstring toJString(JNIEnv* env, const std::string& value);
std::string fromJString(JNIEnv* env, jstring value);
