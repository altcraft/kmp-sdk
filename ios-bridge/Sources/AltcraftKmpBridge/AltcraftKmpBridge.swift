import Foundation
import AltcraftCore

/// Objective-C visible bridge for the core SDK APIs.
///
/// Kotlin calls these methods through the generated cinterop bindings.
@objcMembers
public final class ACCoreBridge: NSObject {
    private var eventHandler: ((String, String?, String?, String?, Bool) -> Void)?
    private var jwtProvider: KmpJwtProvider?

    public override init() {
        super.init()
    }

    private static func decodeModuleConfigs(
        _ json: String?
    ) -> [String: [String: Any]] {
        guard let json,
              let data = json.data(using: .utf8),
              let object = try? JSONSerialization.jsonObject(with: data),
              let configs = object as? [String: Any]
        else {
            return [:]
        }
        return configs.compactMapValues { $0 as? [String: Any] }
    }

    @objc(setAppGroupWithGroupName:)
    public func setAppGroup(groupName: String?) {
        AltcraftSDK.setAppGroup(groupName: groupName)
    }

    /// Installs or replaces the JWT provider.
    ///
    /// Passing `nil` is ignored because the native SDK does not support
    /// removing an already installed provider.
    @objc(setJWTProviderWithProvider:)
    public func setJWTProvider(provider: (() -> String?)?) {
        guard let provider else {
            return
        }
        if jwtProvider == nil {
            let wrapper = KmpJwtProvider(closure: provider)
            jwtProvider = wrapper
            AltcraftSDK.auth.setJWTProvider(provider: wrapper)
        } else {
            jwtProvider?.closure = provider
        }
    }

    /// Builds the native configuration and initializes the SDK.
    ///
    /// `AppInfo` is always forwarded, with empty strings for omitted fields.
    /// `hasEnableLogging` distinguishes an explicit `false` from an omitted
    /// value so the native default can be preserved.
    public func setup(
        apiUrl: String,
        rToken: String?,
        appId: String?,
        appIid: String?,
        appVer: String?,
        enableLogging: Bool,
        hasEnableLogging: Bool,
        moduleConfigsJson: String?,
        pushProviderPriority: [String]?,
        completion: ((Bool) -> Void)?
    ) {
        let appInfo = AppInfo(
            appID: appId ?? "",
            appIID: appIid ?? "",
            appVer: appVer ?? ""
        )
        let moduleConfigs = Self.decodeModuleConfigs(moduleConfigsJson)

        let builder = AltcraftConfiguration.Builder(
            apiUrl: apiUrl,
            rToken: rToken,
            appInfo: appInfo,
            enableLogging: hasEnableLogging ? enableLogging : nil
        )
        if let pushProviderPriority {
            _ = builder.pushConfig(providerPriority: pushProviderPriority)
        }
        AltcraftKmpInitRegistry.shared.applyAll(
            builder: builder,
            moduleConfigs: moduleConfigs
        )
        let configuration = builder.build()

        AltcraftSDK.sdkEvents.subscribe { [weak self] event in
            self?.emit(event)
        }

        AltcraftSDK.initialization(configuration: configuration) { success in
            completion?(success)
        }
    }

    /// Clears native SDK data and forwards completion to Kotlin.
    public func clear(completion: (() -> Void)?) {
        AltcraftSDK.clear {
            completion?()
        }
    }

    /// Asynchronously reads authentication state and returns on the main queue.
    public func isAuthenticated(completion: @escaping (Bool) -> Void) {
        Task {
            let value = await AltcraftSDK.auth.isAuthenticated()
            DispatchQueue.main.async {
                completion(value)
            }
        }
    }

    /// Starts the native authentication flow.
    public func authenticate() {
        AltcraftSDK.auth.authenticate()
    }

    /// Logs the current profile out.
    public func logOut() {
        AltcraftSDK.auth.logOut()
    }

    /// Stores the Kotlin event callback; `nil` stops event delivery.
    public func setEventHandler(
        _ handler: ((String, String?, String?, String?, Bool) -> Void)?
    ) {
        eventHandler = handler
    }

    /// Converts a native event to the primitive values expected by Kotlin.
    private func emit(_ event: Event) {
        let valueJson: String? = {
            guard let value = event.value else { return nil }
            let compatible = value.compactMapValues(jsonCompatibleValue)
            guard JSONSerialization.isValidJSONObject(compatible),
                  let data = try? JSONSerialization.data(
                      withJSONObject: compatible,
                      options: []
                  )
            else {
                return nil
            }
            return String(data: data, encoding: .utf8)
        }()

        eventHandler?(
            event.function,
            event.event?.message,
            event.message,
            valueJson,
            event is ErrorEvent
        )
    }
}

/// Recursively removes values that `JSONSerialization` cannot encode.
///
/// Native SDK models are encoded to plain JSON objects first.
private func jsonCompatibleValue(_ value: Any) -> Any? {
    switch value {
    case let value as ProfileData:
        return encodedJSONObject(value)
    case let value as SubscriptionData:
        return encodedJSONObject(value)
    case let value as CategoryData:
        return encodedJSONObject(value)
    case let value as [String: Any]:
        return value.compactMapValues(jsonCompatibleValue)
    case let value as [Any]:
        return value.compactMap(jsonCompatibleValue)
    case is String, is NSNumber, is NSNull:
        return value
    default:
        return nil
    }
}

/// Encodes a Swift/Objective-C model to a JSON-compatible object.
private func encodedJSONObject<T: Encodable>(_ value: T) -> Any? {
    guard let data = try? JSONEncoder().encode(value) else { return nil }
    return try? JSONSerialization.jsonObject(with: data)
}

/// Adapts a Kotlin closure to the native JWT provider protocol.
private final class KmpJwtProvider: NSObject, JWTInterface {
    var closure: () -> String?

    init(closure: @escaping () -> String?) {
        self.closure = closure
    }

    func getToken() -> String? {
        closure()
    }
}
