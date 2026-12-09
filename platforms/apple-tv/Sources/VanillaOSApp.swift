import SwiftUI

#if os(tvOS)
@main
struct VanillaOSTVApp: App {
    @StateObject private var store = ThemeStore()

    var body: some Scene {
        WindowGroup {
            HomeView()
                .environmentObject(store)
        }
    }
}
#endif
