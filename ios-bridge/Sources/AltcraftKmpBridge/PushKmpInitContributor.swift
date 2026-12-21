import Foundation
import AltcraftCore
import AltcraftPush

final class PushKmpInitContributor: AltcraftKmpInitContributor {
    func contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: [String: [String: Any]]
    ) {
        guard let config = moduleConfigs["push"],
              let providers = config["providerPriority"] as? [Any]
        else {
            return
        }
        _ = builder.pushConfig(
            providerPriority: providers.compactMap { $0 as? String }.map(Self.provider)
        )
    }

    private static func provider(_ value: String) -> String {
        switch value {
        case "apns": return "ios-apns"
        case "fcm": return "ios-firebase"
        case "hms": return "ios-huawei"
        default: return value
        }
    }
}
