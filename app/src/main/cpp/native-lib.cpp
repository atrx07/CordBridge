#include <jni.h>

#include "DiscordSocialBridge.h"
#include "JniHelpers.h"

namespace {

DiscordSocialBridge bridge;

jstring resultToJString(JNIEnv* env, const BridgeResult& result) {
    return toJString(env, toJson(result));
}

} // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_testNativeBridge(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.testNativeBridge());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_initializeDiscordSdk(
    JNIEnv* env,
    jobject /* thiz */,
    jstring applicationId
) {
    return resultToJString(env, bridge.initialize(fromJString(env, applicationId)));
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_startDiscordLogin(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.startAuthorization());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_connectDiscordSdk(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.connect());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_setTestRichPresence(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.setTestRichPresence());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_clearRichPresence(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.clearPresence());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_atrx07_cordbridge_DiscordNativeBridge_runCallbacks(JNIEnv* env, jobject /* thiz */) {
    return resultToJString(env, bridge.runCallbacks());
}
