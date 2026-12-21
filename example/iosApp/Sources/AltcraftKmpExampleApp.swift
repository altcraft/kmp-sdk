import UIKit
import Shared
import AltcraftKmpBridge

/// iOS host application for the shared Compose UI.
///
/// The delegate wires native push and in-app lifecycle hooks before presenting
/// the Kotlin Multiplatform view controller.
@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    var window: UIWindow?
    private let pushBridge = ACPushBridge()
    private let inAppBridge = ACInAppBridge()

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        // Required for screen-based in-app placements.
        inAppBridge.registerLifecycleTracking()

        let window = UIWindow(frame: UIScreen.main.bounds)
        window.rootViewController = MainViewControllerKt.MainViewController()
        window.makeKeyAndVisible()
        self.window = window
        pushBridge.registerForPushNotifications(application: application)
        return true
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        let token = deviceToken.map { String(format: "%02x", $0) }.joined()
        pushBridge.setAPNSToken(token: token)
    }
}
