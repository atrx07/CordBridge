#include "DiscordSocialBridge.h"

#include <sstream>

namespace {

std::string escapeJson(const std::string& value) {
    std::ostringstream escaped;

    for (const char ch : value) {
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
                escaped << ch;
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

BridgeResult DiscordSocialBridge::testNativeBridge() const {
    return {
        true,
        "native_bridge_ready",
        "Kotlin reached the atrx_discord_bridge native library."
    };
}

BridgeResult DiscordSocialBridge::initialize(const std::string& applicationId) {
    if (applicationId.empty()) {
        return {
            false,
            "missing_application_id",
            "Discord Application ID is missing. Add it in local.properties or Gradle properties."
        };
    }

    return {
        false,
        "discord_sdk_not_wired",
        "Native bridge received Discord Application ID " + applicationId + ". Add the Discord Social SDK files to initialize the client."
    };
}

BridgeResult DiscordSocialBridge::startAuthorization() const {
    return sdkNotWired("Discord login");
}

BridgeResult DiscordSocialBridge::connect() const {
    return sdkNotWired("Discord SDK connect");
}

BridgeResult DiscordSocialBridge::setTestRichPresence() const {
    return sdkNotWired("Set test Rich Presence");
}

BridgeResult DiscordSocialBridge::clearPresence() const {
    return sdkNotWired("Clear Rich Presence");
}

BridgeResult DiscordSocialBridge::runCallbacks() const {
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
