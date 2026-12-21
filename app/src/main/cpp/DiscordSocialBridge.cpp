#include "DiscordSocialBridge.h"
#include "JniHelpers.h"

#include <iomanip>
#include <sstream>

namespace {

std::string escapeJson(const std::string& value) {
    std::ostringstream escaped;

    for (const unsigned char ch : value) {
        switch (ch) {
            case '"':
                escaped << "\\\"";
                break;
            case '\\':
                escaped << "\\\\";
                break;
            case '\b':
                escaped << "\\b";
                break;
            case '\f':
                escaped << "\\f";
                break;
            case '\n':
                escaped << "\\n";
                break;
            case '\r':
                escaped << "\\r";
                break;
            case '\t':
                escaped << "\\t";
                break;
            default:
                if (ch < 0x20) {
                    escaped << "\\u"
                            << std::hex << std::setw(4) << std::setfill('0')
                            << static_cast<int>(ch);
                } else {
                    escaped << static_cast<char>(ch);
                }
                break;
        }
    }

    return escaped.str();
}

BridgeResult sdkNotWired(const std::string& action) {
    return {
        false,
        "discord_sdk_not_wired",
        action + " reached the native bridge. Add the Discord Social SDK files before enabling this call."
    };
}

} // namespace

BridgeResult DiscordSocialBridge::testNativeBridge() {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("testNativeBridge called");
    return {
        true,
        "native_bridge_ready",
        "Kotlin reached the atrx_discord_bridge native library."
    };
}

BridgeResult DiscordSocialBridge::initialize(const std::string& applicationId) {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("initialize called with appId: %s", applicationId.c_str());
    if (applicationId.empty()) {
        return {
            false,
            "missing_application_id",
            "Discord Application ID is missing. Add it in local.properties or Gradle properties."
        };
    }

    applicationId_ = applicationId;
    initialized_ = true;

    return {
        false,
        "discord_sdk_not_wired",
        "Native bridge received Discord Application ID " + applicationId + ". Add the Discord Social SDK files to initialize the client."
    };
}

BridgeResult DiscordSocialBridge::startAuthorization() {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("startAuthorization called");
    return sdkNotWired("Discord login");
}

BridgeResult DiscordSocialBridge::connect() {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("connect called");
    return sdkNotWired("Discord SDK connect");
}

BridgeResult DiscordSocialBridge::setTestRichPresence() {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("setTestRichPresence called");
    return sdkNotWired("Set test Rich Presence");
}

BridgeResult DiscordSocialBridge::clearPresence() {
    std::lock_guard<std::mutex> lock(mutex_);
    LOGI("clearPresence called");
    return sdkNotWired("Clear Rich Presence");
}

BridgeResult DiscordSocialBridge::runCallbacks() {
    std::lock_guard<std::mutex> lock(mutex_);
    return {
        true,
        "callbacks_idle",
        "No Discord SDK client exists yet; callback pumping is idle."
    };
}

std::string toJson(const BridgeResult& result) {
    std::ostringstream json;
    json << "{\"ok\":" << (result.ok ? "true" : "false")
         << ",\"code\":\"" << escapeJson(result.code)
         << "\",\"message\":\"" << escapeJson(result.message)
         << "\"}";
    return json.str();
}
