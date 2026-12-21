import Foundation
import AltcraftCore

protocol AltcraftKmpInitContributor: AnyObject {
    func contribute(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: [String: [String: Any]]
    )
}

final class AltcraftKmpInitRegistry {
    static let shared = AltcraftKmpInitRegistry()

    private let contributors: [AltcraftKmpInitContributor] = [
        PushKmpInitContributor(),
        InAppKmpInitContributor()
    ]

    private init() {}

    func applyAll(
        builder: AltcraftConfiguration.Builder,
        moduleConfigs: [String: [String: Any]]
    ) {
        for contributor in contributors {
            contributor.contribute(builder: builder, moduleConfigs: moduleConfigs)
        }
    }
}
