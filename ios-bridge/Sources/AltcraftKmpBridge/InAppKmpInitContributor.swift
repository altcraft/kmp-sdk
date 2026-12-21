import Foundation
import AltcraftCore
import AltcraftInApp

final class InAppKmpInitContributor: AltcraftKmpInitContributor {
    func contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: [String: [String: Any]]
    ) {
        guard let config = moduleConfigs["inapp"] else { return }
        let intervalMs = (config["placementsRequestIntervalMs"] as? NSNumber)?
            .doubleValue ?? 1_800_000
        _ = builder.inAppConfig(
            inAppAutoRequest: config["inAppAutoRequest"] as? Bool ?? true,
            placementsRequestInterval: .init(
                value: intervalMs / 1000,
                unit: .seconds
            ),
            maxPlacements: (config["maxPlacements"] as? NSNumber)?.intValue ?? 500
        )
    }
}
