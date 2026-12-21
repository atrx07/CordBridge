#pragma once

#include <mutex>
#include <string>

struct BridgeResult {
    bool ok;
    std::string code;
    std::string message;
};

class DiscordSocialBridge {
public:
    BridgeResult testNativeBridge();
    BridgeResult initialize(const std::string& applicationId);
    BridgeResult startAuthorization();
    BridgeResult connect();
    BridgeResult setTestRichPresence();
    BridgeResult clearPresence();
    BridgeResult runCallbacks();

private:
    mutable std::mutex mutex_;
    std::string applicationId_;
    bool initialized_{false};
};

std::string toJson(const BridgeResult& result);
