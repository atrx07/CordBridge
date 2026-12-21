cmake_minimum_required(VERSION 3.22.1)

project(atrx_discord_bridge)

add_library(
    atrx_discord_bridge
    SHARED
    native-lib.cpp
    DiscordSocialBridge.cpp
    JniHelpers.cpp
)

target_compile_features(atrx_discord_bridge PRIVATE cxx_std_20)

target_include_directories(
    atrx_discord_bridge
    PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
    # TODO: After the Discord SDK is available, add the native include path
    # that contains discordpp.h.
)

find_library(log-lib log)

target_link_libraries(
    atrx_discord_bridge
    ${log-lib}
)

# TODO: Place the Discord Android SDK AAR at app/libs/discord_partner_sdk.aar
# and link the SDK target here after inspecting the package's Prefab/CMake
# structure.
