import Foundation
import UserNotifications
import AltcraftCore
import AltcraftPush

private let appGroup = Bundle.main.object(forInfoDictionaryKey: "AltcraftAppGroup") as? String ?? ""
private let jwtKey = "JWT_KEY"

final class JwtProvider: JWTInterface {
    func getToken() -> String? {
        UserDefaults(suiteName: appGroup)?.string(forKey: jwtKey)
    }
}

class NotificationService: UNNotificationServiceExtension {
    private let jwtProvider = JwtProvider()

    override func didReceive(
        _ request: UNNotificationRequest,
        withContentHandler contentHandler: @escaping (UNNotificationContent) -> Void
    ) {
        AltcraftNSE.setAppGroup(groupName: appGroup)
        AltcraftNSE.setJWTProvider(provider: jwtProvider)

        if AltcraftNSE.isAltcraftPush(request) {
            AltcraftNSE.handleNotificationRequest(
                request: request,
                contentHandler: contentHandler
            )
        } else {
            contentHandler(request.content)
        }
    }

    override func serviceExtensionTimeWillExpire() {
        AltcraftNSE.serviceExtensionTimeWillExpire()
    }
}
