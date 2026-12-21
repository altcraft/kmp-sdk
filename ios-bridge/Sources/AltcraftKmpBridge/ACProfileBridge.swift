import Foundation
import AltcraftCore
import AltcraftProfile

/// Objective-C visible bridge for profile updates.
@objcMembers
public final class ACProfileBridge: NSObject {
    public override init() {
        super.init()
    }

    /// Updates profile fields decoded from the Kotlin JSON payload.
    @objc(updateProfileFieldsWithProfileFieldsJson:skipTriggers:hasSkipTriggers:)
    public func updateProfileFields(
        profileFieldsJson: String?,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.profile.updateProfileFields(
            profileFields: Self.decodeMap(profileFieldsJson),
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Decodes a JSON object from Kotlin into a dictionary.
    private static func decodeMap(_ json: String?) -> [String: Any?]? {
        guard let json,
              let data = json.data(using: .utf8),
              let object = try? JSONSerialization.jsonObject(with: data) as? [String: Any]
        else {
            return nil
        }

        var result: [String: Any?] = [:]
        for (key, value) in object {
            result[key] = value
        }
        return result
    }
}
