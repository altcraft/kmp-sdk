import Foundation
import AltcraftCore
import AltcraftTarget

/// Objective-C visible bridge for target events.
@objcMembers
public final class ACTargetBridge: NSObject {
    public override init() {
        super.init()
    }

    /// Sends a target event with JSON-encoded payloads and an optional subscription.
    ///
    /// Kotlin currently does not expose `altcraftClientId`; the value is passed
    /// through for compatibility with the native SDK signature.
    @objc(sendTargetWithSid:altcraftClientId:eventName:sendMessageId:payloadJson:matchingJson:matchingType:profileFieldsJson:subscriptionJson:utmCampaign:utmContent:utmKeyword:utmMedium:utmSource:utmTemp:)
    public func sendTarget(
        sid: String,
        altcraftClientId: String,
        eventName: String,
        sendMessageId: String?,
        payloadJson: String?,
        matchingJson: String?,
        matchingType: String?,
        profileFieldsJson: String?,
        subscriptionJson: String?,
        utmCampaign: String?,
        utmContent: String?,
        utmKeyword: String?,
        utmMedium: String?,
        utmSource: String?,
        utmTemp: String?
    ) {
        let utm = UTM(
            campaign: utmCampaign,
            content: utmContent,
            keyword: utmKeyword,
            medium: utmMedium,
            source: utmSource,
            temp: utmTemp
        )
        let hasUTM = [utmCampaign, utmContent, utmKeyword, utmMedium, utmSource, utmTemp]
            .contains { $0 != nil }

        AltcraftSDK.target.sendTarget(
            sid: sid,
            altcraftClientID: altcraftClientId,
            eventName: eventName,
            sendMessageId: sendMessageId,
            payload: Self.decodeMap(payloadJson),
            matching: Self.decodeMap(matchingJson),
            matchingType: matchingType,
            profileFields: Self.decodeMap(profileFieldsJson),
            subscription: Self.decodeSubscription(subscriptionJson)?.toSwift(),
            utm: hasUTM ? utm : nil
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

    /// Converts the common subscription JSON object to the ObjC subscription model.
    ///
    /// Unknown types and objects missing required fields are ignored.
    private static func decodeSubscription(_ json: String?) -> SubscriptionObjC? {
        guard let json,
              let data = json.data(using: .utf8),
              let object = try? JSONSerialization.jsonObject(with: data) as? [String: Any]
        else {
            return nil
        }

        let type = object["type"] as? String ?? object["channel"] as? String ?? ""
        let resourceId = (object["resource_id"] as? NSNumber)?.intValue
            ?? (object["resource_id"] as? Int)
            ?? 0
        let status = object["status"] as? String
        let priority = (object["priority"] as? NSNumber)?.intValue
        let customFields = object["custom_fields"] as? NSDictionary
        let cats = object["cats"] as? [String]

        switch type {
        case "email":
            guard let email = object["email"] as? String else { return nil }
            return EmailSubscriptionObjC(
                resourceId: NSNumber(value: resourceId),
                email: email,
                status: status,
                priority: priority.map { NSNumber(value: $0) },
                customFields: customFields,
                cats: cats
            )
        case "sms":
            guard let phone = object["phone"] as? String else { return nil }
            return SmsSubscriptionObjC(
                resourceId: NSNumber(value: resourceId),
                phone: phone,
                status: status,
                priority: priority.map { NSNumber(value: $0) },
                customFields: customFields,
                cats: cats
            )
        case "push":
            guard let provider = object["provider"] as? String,
                  let subscriptionId = object["subscription_id"] as? String
            else {
                return nil
            }
            return PushSubscriptionObjC(
                resourceId: NSNumber(value: resourceId),
                provider: provider,
                subscriptionId: subscriptionId,
                status: status,
                priority: priority.map { NSNumber(value: $0) },
                customFields: customFields,
                cats: cats
            )
        case "cc_data":
            let channel = object["cc_channel"] as? String ?? type
            let ccData = object["cc_data"] as? NSDictionary ?? NSDictionary()
            return CcDataSubscriptionObjC(
                resourceId: NSNumber(value: resourceId),
                channel: channel,
                ccData: ccData,
                status: status,
                priority: priority.map { NSNumber(value: $0) },
                customFields: customFields,
                cats: cats
            )
        default:
            return nil
        }
    }
}
