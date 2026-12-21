#pragma once

#include <string>

struct BridgeResult {
    bool ok;
    std::string code;
    std::string message;
};

class DiscordSocialBridge {
public:
    BridgeResult testNativeBridge() const;
    BridgeResult initialize(const std::string& applicationId);
    BridgeResult startAuthorization() const;
    BridgeResult connect() const;
    BridgeResult setTestRichPresence() const;
    BridgeResult clearPresence() const;
    BridgeResult runCallbacks() const;
};

std::string toJson(const BridgeResult& result);
