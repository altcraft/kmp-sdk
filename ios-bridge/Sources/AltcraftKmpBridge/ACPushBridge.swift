import Foundation
import UIKit
import AltcraftCore
import AltcraftPush

/// Objective-C visible bridge for push notifications.
///
/// The host app registers for remote notifications and forwards the APNs token
/// through this bridge.
@objcMembers
public final class ACPushBridge: NSObject {
    private var apnsProvider: KmpApnsProvider?

    public override init() {
        super.init()
    }

    /// Requests notification permissions and registers with APNs.
    @objc(registerForPushNotifications:)
    public func registerForPushNotifications(application: UIApplication) {
        AltcraftSDK.push.notificationManager.registerForPushNotifications(for: application)
    }

    /// Installs the APNs token provider once and updates it on later calls.
    ///
    /// A non-nil token immediately asks the native SDK to resolve the current
    /// provider token.
    @objc(setAPNSToken:)
    public func setAPNSToken(token: String?) {
        if let apnsProvider {
            apnsProvider.token = token
        } else {
            let provider = KmpApnsProvider(token: token)
            apnsProvider = provider
            AltcraftSDK.push.token.setAPNSTokenProvider(provider)
        }
        if token != nil {
            AltcraftSDK.push.token.getToken()
        }
    }

    /// Subscribes to push notifications using JSON-encoded optional arguments.
    @objc(pushSubscribeWithSync:profileFieldsJson:customFieldsJson:catsJson:replace:hasReplace:skipTriggers:hasSkipTriggers:)
    public func pushSubscribe(
        sync: Bool,
        profileFieldsJson: String?,
        customFieldsJson: String?,
        catsJson: String?,
        replace: Bool,
        hasReplace: Bool,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.push.subscription.subscribe(
            sync: sync,
            profileFields: Self.decodeMap(profileFieldsJson),
            customFields: Self.decodeMap(customFieldsJson),
            cats: Self.decodeCats(catsJson),
            replace: hasReplace ? replace : nil,
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Suspends the current push subscription.
    @objc(pushSuspendWithSync:profileFieldsJson:customFieldsJson:catsJson:replace:hasReplace:skipTriggers:hasSkipTriggers:)
    public func pushSuspend(
        sync: Bool,
        profileFieldsJson: String?,
        customFieldsJson: String?,
        catsJson: String?,
        replace: Bool,
        hasReplace: Bool,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.push.subscription.suspend(
            sync: sync,
            profileFields: Self.decodeMap(profileFieldsJson),
            customFields: Self.decodeMap(customFieldsJson),
            cats: Self.decodeCats(catsJson),
            replace: hasReplace ? replace : nil,
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Removes the current push subscription.
    @objc(pushUnsubscribeWithSync:profileFieldsJson:customFieldsJson:catsJson:replace:hasReplace:skipTriggers:hasSkipTriggers:)
    public func pushUnsubscribe(
        sync: Bool,
        profileFieldsJson: String?,
        customFieldsJson: String?,
        catsJson: String?,
        replace: Bool,
        hasReplace: Bool,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.push.subscription.unsubscribe(
            sync: sync,
            profileFields: Self.decodeMap(profileFieldsJson),
            customFields: Self.decodeMap(customFieldsJson),
            cats: Self.decodeCats(catsJson),
            replace: hasReplace ? replace : nil,
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Restores a suspended subscription; the callback receives HTTP code and JSON body.
    @objc(unSuspendWithCompletion:)
    public func unSuspend(completion: @escaping (Int, String?) -> Void) {
        AltcraftSDK.push.subscription.unSuspend { response in
            completion(response?.httpCode ?? 0, Self.encodeBody(response?.response))
        }
    }

    /// Returns the latest subscription status.
    @objc(latestWithCompletion:)
    public func latest(completion: @escaping (Int, String?) -> Void) {
        AltcraftSDK.push.subscription.latest { response in
            completion(response?.httpCode ?? 0, Self.encodeBody(response?.response))
        }
    }

    /// Returns the subscription active on this device.
    @objc(currentWithCompletion:)
    public func current(completion: @escaping (Int, String?) -> Void) {
        AltcraftSDK.push.subscription.current { response in
            completion(response?.httpCode ?? 0, Self.encodeBody(response?.response))
        }
    }

    /// Returns the latest subscription status for a specific provider.
    @objc(latestForProviderWithProvider:completion:)
    public func latestForProvider(
        provider: String?,
        completion: @escaping (Int, String?) -> Void
    ) {
        AltcraftSDK.push.subscription.latestForProvider(provider: provider) { response in
            completion(response?.httpCode ?? 0, Self.encodeBody(response?.response))
        }
    }

    /// Returns the current provider and token, or `nil` values when unavailable.
    @objc(getTokenWithCompletion:)
    public func getToken(completion: @escaping (String?, String?) -> Void) {
        AltcraftSDK.push.token.getToken { token in
            completion(token?.provider, token?.token)
        }
    }

    /// Supplies a token obtained outside the SDK.
    @objc(setTokenWithProvider:token:)
    public func setToken(provider: String, token: String?) {
        AltcraftSDK.push.token.setToken(provider: provider, pushToken: token)
    }

    /// Forces a token refresh and upload.
    @objc(forcedTokenUpdateWithCompletion:)
    public func forcedTokenUpdate(completion: (() -> Void)?) {
        AltcraftSDK.push.token.forcedTokenUpdate {
            completion?()
        }
    }

    /// Deletes the token for the given provider.
    @objc(deleteTokenWithProvider:completion:)
    public func deleteToken(provider: String, completion: (() -> Void)?) {
        AltcraftSDK.push.token.deleteToken(provider: provider) {
            completion?()
        }
    }

    /// Changes the provider priority order.
    @objc(changeProviderPriorityWithList:)
    public func changeProviderPriority(list: [String]) {
        AltcraftSDK.push.token.changeProviderPriority(list)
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

    /// Decodes the category array emitted by Kotlin.
    private static func decodeCats(_ json: String?) -> [CategoryData]? {
        guard let json, let data = json.data(using: .utf8) else {
            return nil
        }
        return try? JSONDecoder().decode([CategoryData].self, from: data)
    }

    /// Encodes a native response model to JSON for the Kotlin layer.
    private static func encodeBody<T: Encodable>(_ value: T?) -> String? {
        guard let value else { return nil }
        guard let data = try? JSONEncoder().encode(value) else { return nil }
        return String(data: data, encoding: .utf8)
    }
}

/// Holds the APNs token supplied by the host application.
private final class KmpApnsProvider: NSObject, APNSInterface {
    var token: String?

    init(token: String?) {
        self.token = token
    }

    func getToken(completion: @escaping (String?) -> Void) {
        completion(token)
    }
}
