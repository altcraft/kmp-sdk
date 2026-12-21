// swift-tools-version: 5.10
import PackageDescription

let package = Package(
    name: "kmp-sdk",
    platforms: [
        .iOS(.v13)
    ],
    products: [
        .library(
            name: "kmp-sdk",
            targets: ["AltcraftKmpBridge"]
        )
    ],
    dependencies: [
        .package(
            url: "https://github.com/altcraft/ios-sdk",
            exact: "2.0.1"
        )
    ],
    targets: [
        .target(
            name: "AltcraftKmpBridge",
            dependencies: [
                .product(name: "AltcraftCore", package: "ios-sdk"),
                .product(name: "AltcraftPush", package: "ios-sdk"),
                .product(name: "AltcraftTarget", package: "ios-sdk"),
                .product(name: "AltcraftProfile", package: "ios-sdk"),
                .product(name: "AltcraftInApp", package: "ios-sdk")
            ],
            path: "ios-bridge/Sources/AltcraftKmpBridge"
        )
    ],
    swiftLanguageVersions: [.v5]
)
