import SwiftUI
#if canImport(UIKit)
import UIKit
#endif

public struct HomeView: View {
    @EnvironmentObject var store: ThemeStore
    @FocusState private var focusedAppID: String?
    @State private var showStylePicker = false
    @State private var toastMessage: String?

    private var currentApp: TVAppShortcut {
        store.apps.first { $0.id == focusedAppID } ?? store.apps[0]
    }

    public init() {}

    public var body: some View {
        let st = store.activeStyle
        ZStack {
            st.bgColor.ignoresSafeArea()

            // Ambient radial glow behind focused app
            RadialGradient(
                colors: [currentApp.tint.opacity(0.38), .clear],
                center: UnitPoint(x: 0.58, y: 0.32),
                startRadius: 20,
                endRadius: 680
            )
            .ignoresSafeArea()
            .animation(.easeInOut(duration: 0.45), value: currentApp.id)

            VStack(alignment: .leading, spacing: 36) {
                // Top-Right tvOS Frosted Status Pill & Style Trigger
                HStack {
                    Text("vanillaOS")
                        .font(.system(size: 32, weight: .bold, design: st == .retro ? .monospaced : .default))
                        .foregroundStyle(st.fgColor)
                    Spacer()
                    Button {
                        showStylePicker = true
                    } label: {
                        HStack(spacing: 14) {
                            Image(systemName: "paintpalette.fill")
                            Text(st.title)
                            Text("·")
                            Text(Date.now, style: .time)
                        }
                        .font(.system(size: 22, weight: .semibold))
                        .padding(.horizontal, 26)
                        .padding(.vertical, 12)
                    }
                    .buttonStyle(.card)
                }

                Spacer()

                // Cinematic Top Shelf Lockup
                VStack(alignment: .leading, spacing: 10) {
                    Text(currentApp.category.uppercased())
                        .font(.system(size: 16, weight: .semibold, design: .monospaced))
                        .tracking(3)
                        .foregroundStyle(st.fgColor.opacity(0.68))
                    Text(currentApp.name)
                        .font(.system(size: 76, weight: .heavy))
                        .foregroundStyle(st.fgColor)
                    Text("Active Style: \(st.title) — \(st.subtitle)")
                        .font(.system(size: 24, weight: .medium))
                        .foregroundStyle(st.fgColor.opacity(0.76))
                }
                .animation(.easeOut(duration: 0.25), value: currentApp.id)

                // Frosted 6-App Dock Tray (Native tvOS Focus Parallax!)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 30) {
                        ForEach(store.apps) { app in
                            Button {
                                launch(app)
                            } label: {
                                VStack(spacing: 14) {
                                    Image(systemName: app.symbol)
                                        .font(.system(size: 46, weight: .semibold))
                                        .foregroundStyle(.white)
                                    Text(app.name)
                                        .font(.system(size: 22, weight: .bold))
                                        .foregroundStyle(.white)
                                }
                                .frame(width: 256, height: 154)
                                .background(
                                    LinearGradient(
                                        colors: [app.tint, app.tint.opacity(0.65)],
                                        startPoint: .topLeading,
                                        endPoint: .bottomTrailing
                                    )
                                )
                                .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
                            }
                            .buttonStyle(.card)
                            .focused($focusedAppID, equals: app.id)
                        }
                    }
                    .padding(.horizontal, 36)
                    .padding(.vertical, 32)
                }
                .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 46, style: .continuous))
            }
            .padding(64)

            if let msg = toastMessage {
                VStack {
                    Spacer()
                    Text(msg)
                        .font(.system(size: 22, weight: .semibold))
                        .padding(.horizontal, 32)
                        .padding(.vertical, 14)
                        .background(.ultraThinMaterial, in: Capsule())
                        .padding(.bottom, 32)
                }
            }
        }
        .onAppear { focusedAppID = store.apps.first?.id }
        .sheet(isPresented: $showStylePicker) {
            StylePickerSheet(store: store)
        }
    }

    private func launch(_ app: TVAppShortcut) {
        #if os(tvOS)
        guard let url = URL(string: app.schemeURL) else { return }
        if app.id == "compassplate" {
            showToast("compassplate on tvOS uses stream handoff (see platforms/apple-tv/README.md)")
            return
        }
        UIApplication.shared.open(url) { ok in
            if !ok { showToast("\(app.name) is not installed on this Apple TV") }
        }
        #endif
    }

    private func showToast(_ text: String) {
        toastMessage = text
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.6) {
            if toastMessage == text { toastMessage = nil }
        }
    }
}

struct StylePickerSheet: View {
    @ObservedObject var store: ThemeStore
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            List(VanillaStyle.allCases) { style in
                Button {
                    store.activeStyle = style
                    dismiss()
                } label: {
                    HStack {
                        Circle()
                            .fill(style.accentColor)
                            .frame(width: 24, height: 24)
                        VStack(alignment: .leading) {
                            Text(style.title).font(.headline)
                            Text(style.subtitle).font(.caption).foregroundStyle(.secondary)
                        }
                        Spacer()
                        if store.activeStyle == style {
                            Image(systemName: "checkmark.circle.fill")
                        }
                    }
                }
            }
            .navigationTitle("vanillaOS Style")
        }
    }
}
