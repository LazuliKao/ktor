#!/bin/bash

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( dirname "$SCRIPT_DIR" )"
export OHOS_NDK_HOME=/kmp/linux
if [ "$(uname -s)" = "Linux" ]; then
  export LD_LIBRARY_PATH=${LD_LIBRARY_PATH:+${LD_LIBRARY_PATH}:}/usr/lib/x86_64-linux-gnu
  export LD_PRELOAD=/usr/lib/x86_64-linux-gnu/libstdc++.so.6
fi
cd "$PROJECT_ROOT" || exit 1

./gradlew :ktor-io:generateMetadataFileForOhosArm64Publication || exit 1
./gradlew :ktor-util:generateMetadataFileForOhosArm64Publication  || exit 2
./gradlew :ktor-http:generateMetadataFileForOhosArm64Publication  || exit 3
./gradlew :ktor-events:generateMetadataFileForOhosArm64Publication  || exit 4
./gradlew :ktor-sse:generateMetadataFileForOhosArm64Publication  || exit 5
./gradlew :ktor-websockets:generateMetadataFileForOhosArm64Publication  || exit 6
./gradlew :ktor-serialization:generateMetadataFileForOhosArm64Publication  || exit 7
./gradlew :ktor-websocket-serialization:generateMetadataFileForOhosArm64Publication  || exit 8
./gradlew :ktor-serialization-kotlinx:generateMetadataFileForOhosArm64Publication  || exit 9
./gradlew :ktor-serialization-kotlinx-json:generateMetadataFileForOhosArm64Publication  || exit 10
./gradlew :ktor-client-core:generateMetadataFileForOhosArm64Publication  || exit 11
./gradlew :ktor-client-content-negotiation:generateMetadataFileForOhosArm64Publication  || exit 12
./gradlew :ktor-client-cio:generateMetadataFileForOhosArm64Publication  || exit 13
./gradlew :ktor-client-json:generateMetadataFileForOhosArm64Publication  || exit 14
./gradlew :ktor-client-logging:generateMetadataFileForOhosArm64Publication  || exit 15

exit 0