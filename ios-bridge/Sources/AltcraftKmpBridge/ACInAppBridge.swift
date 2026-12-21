import Foundation
import UIKit
import AltcraftCore
import AltcraftInApp

/// Objective-C visible bridge for in-app messages.
///
/// In addition to the Kotlin API, the host app must call
/// `registerLifecycleTracking()` during application startup.
@objcMembers
public final class ACInAppBridge: NSObject {
    public override init() {
        super.init()
    }

    /// Enables native lifecycle tracking used by screen-based placements.
    @objc(registerLifecycleTracking)
    public func registerLifecycleTracking() {
        AltcraftSDK.inApp.registerLifecycleTracking()
    }

    /// Subscribes to in-app messages using JSON-encoded optional arguments.
    @objc(inAppSubscribeWithSync:profileFieldsJson:customFieldsJson:catsJson:replace:hasReplace:skipTriggers:hasSkipTriggers:)
    public func inAppSubscribe(
        sync: Bool,
        profileFieldsJson: String?,
        customFieldsJson: String?,
        catsJson: String?,
        replace: Bool,
        hasReplace: Bool,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.inApp.subscription.subscribe(
            sync: sync,
            profileFields: Self.decodeMap(profileFieldsJson),
            customFields: Self.decodeMap(customFieldsJson) ?? [:],
            cats: Self.decodeCats(catsJson),
            replace: hasReplace ? replace : nil,
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Removes the current in-app subscription.
    @objc(inAppUnsubscribeWithSync:profileFieldsJson:customFieldsJson:catsJson:replace:hasReplace:skipTriggers:hasSkipTriggers:)
    public func inAppUnsubscribe(
        sync: Bool,
        profileFieldsJson: String?,
        customFieldsJson: String?,
        catsJson: String?,
        replace: Bool,
        hasReplace: Bool,
        skipTriggers: Bool,
        hasSkipTriggers: Bool
    ) {
        AltcraftSDK.inApp.subscription.unsubscribe(
            sync: sync,
            profileFields: Self.decodeMap(profileFieldsJson),
            customFields: Self.decodeMap(customFieldsJson) ?? [:],
            cats: Self.decodeCats(catsJson),
            replace: hasReplace ? replace : nil,
            skipTriggers: hasSkipTriggers ? skipTriggers : nil
        )
    }

    /// Informs the SDK which screen is currently visible.
    @objc(setScreenWithScreen:)
    public func setScreen(screen: String) {
        AltcraftSDK.inApp.setScreen(screen: screen)
    }

    /// Fires a named in-app trigger.
    @objc(triggerWithName:)
    public func trigger(name: String) {
        AltcraftSDK.inApp.trigger(name: name)
    }

    /// Requests fresh placements.
    @objc(getPlacements)
    public func getPlacements() {
        AltcraftSDK.inApp.getPlacements()
    }

    /// Applies animation specs decoded from the Kotlin payload.
    @objc(setAnimationsJson:)
    public func setAnimations(json: String?) {
        let specs = Self.decodeAnimations(json)

        AltcraftSDK.inApp.animation { animator in
            // Prefer a company-specific spec and fall back to the global one.
            guard let spec = specs.first(where: {
                $0.companyId != nil && $0.companyId == animator.companyId
            }) ?? specs.first(where: { $0.companyId == nil }),
            spec.hasAnimatedProperties else {
                return
            }

            animator.prepare { view in
                spec.prepare(view)
            }
            animator.animate(
                duration: spec.duration,
                delay: spec.delay,
                options: spec.curveOption,
                animations: { view in
                    spec.animate(view)
                },
                completion: nil
            )
        }
    }

    /// Starts forwarding raw JSON content on the main queue.
    @objc(subscribeJsonContentWithHandler:)
    public func subscribeJsonContent(handler: @escaping (String) -> Void) {
        AltcraftSDK.inApp.jsonContent.subscribe { json in
            DispatchQueue.main.async {
                handler(json)
            }
        }
    }

    /// Stops forwarding raw JSON content.
    @objc(unsubscribeJsonContent)
    public func unsubscribeJsonContent() {
        AltcraftSDK.inApp.jsonContent.unsubscribe()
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

    /// Decodes animation specs; invalid or empty JSON yields an empty array.
    private static func decodeAnimations(_ json: String?) -> [AnimationSpec] {
        guard let json,
              let data = json.data(using: .utf8),
              let raw = try? JSONSerialization.jsonObject(with: data) as? [[String: Any]]
        else {
            return []
        }
        return raw.map(AnimationSpec.init)
    }
}

/// UIKit animation specification decoded from the Kotlin payload.
private struct AnimationSpec {
    let companyId: Int?
    let duration: TimeInterval
    let delay: TimeInterval
    let easing: String
    let alphaFrom: CGFloat?
    let alphaTo: CGFloat?
    let translateXFrom: CGFloat?
    let translateXTo: CGFloat?
    let translateYFrom: CGFloat?
    let translateYTo: CGFloat?
    let scaleXFrom: CGFloat?
    let scaleXTo: CGFloat?
    let scaleYFrom: CGFloat?
    let scaleYTo: CGFloat?
    let rotationFrom: CGFloat?
    let rotationTo: CGFloat?

    init(dict: [String: Any]) {
        companyId = (dict["companyId"] as? NSNumber)?.intValue
        duration = ((dict["durationMs"] as? NSNumber)?.doubleValue ?? 350.0) / 1000.0
        delay = ((dict["delayMs"] as? NSNumber)?.doubleValue ?? 0.0) / 1000.0
        easing = dict["easing"] as? String ?? "easeInOut"
        alphaFrom = Self.cgFloat(dict, "alphaFrom")
        alphaTo = Self.cgFloat(dict, "alphaTo")
        translateXFrom = Self.cgFloat(dict, "translateXFrom")
        translateXTo = Self.cgFloat(dict, "translateXTo")
        translateYFrom = Self.cgFloat(dict, "translateYFrom")
        translateYTo = Self.cgFloat(dict, "translateYTo")
        scaleXFrom = Self.cgFloat(dict, "scaleXFrom")
        scaleXTo = Self.cgFloat(dict, "scaleXTo")
        scaleYFrom = Self.cgFloat(dict, "scaleYFrom")
        scaleYTo = Self.cgFloat(dict, "scaleYTo")
        rotationFrom = Self.cgFloat(dict, "rotationFrom")
        rotationTo = Self.cgFloat(dict, "rotationTo")
    }

    /// Returns `true` when the spec changes at least one visual property.
    var hasAnimatedProperties: Bool {
        alphaFrom != nil || alphaTo != nil || hasTransform
    }

    /// Returns `true` when any translation, scale or rotation value is present.
    private var hasTransform: Bool {
        translateXFrom != nil || translateXTo != nil ||
            translateYFrom != nil || translateYTo != nil ||
            scaleXFrom != nil || scaleXTo != nil ||
            scaleYFrom != nil || scaleYTo != nil ||
            rotationFrom != nil || rotationTo != nil
    }

    /// Applies the initial animation state before UIKit starts animating.
    @MainActor
    func prepare(_ view: UIView) {
        if alphaFrom != nil || alphaTo != nil {
            view.alpha = alphaFrom ?? 1
        }
        if hasTransform {
            view.transform = transform(from: true)
        }
    }

    /// Applies the target animation state.
    @MainActor
    func animate(_ view: UIView) {
        if alphaFrom != nil || alphaTo != nil {
            view.alpha = alphaTo ?? 1
        }
        if hasTransform {
            view.transform = transform(from: false)
        }
    }

    /// Builds the start or end transform; rotation is converted from degrees.
    private func transform(from: Bool) -> CGAffineTransform {
        var transform = CGAffineTransform(
            translationX: from ? translateXFrom ?? 0 : translateXTo ?? 0,
            y: from ? translateYFrom ?? 0 : translateYTo ?? 0
        )
        transform = transform.scaledBy(
            x: from ? scaleXFrom ?? 1 : scaleXTo ?? 1,
            y: from ? scaleYFrom ?? 1 : scaleYTo ?? 1
        )
        let rotation = from ? rotationFrom ?? 0 : rotationTo ?? 0
        transform = transform.rotated(by: rotation * .pi / 180)
        return transform
    }

    /// Maps the shared easing name to a UIKit curve option.
    var curveOption: UIView.AnimationOptions {
        switch easing {
        case "linear": return .curveLinear
        case "easeIn": return .curveEaseIn
        case "easeInOut": return .curveEaseInOut
        default: return .curveEaseOut
        }
    }

    /// Reads a numeric value from the decoded JSON dictionary.
    private static func cgFloat(_ dict: [String: Any], _ key: String) -> CGFloat? {
        guard let number = dict[key] as? NSNumber else { return nil }
        return CGFloat(number.doubleValue)
    }
}
