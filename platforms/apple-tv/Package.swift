// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "vanillaOS-tvOS",
    platforms: [.tvOS(.v17)],
    products: [
        .library(name: "VanillaOSTV", targets: ["VanillaOSTV"])
    ],
    targets: [
        .target(name: "VanillaOSTV", path: "Sources")
    ]
)
