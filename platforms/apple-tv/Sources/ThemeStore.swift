import SwiftUI

public enum VanillaStyle: String, CaseIterable, Identifiable {
    case vanilla, appletv, wii, carouselFlat = "carousel_flat", carousel3d = "carousel_3d"
    case noir, xmb, retro, nordic

    public var id: String { rawValue }

    public var title: String {
        switch self {
        case .vanilla: return "vanillaOS"
        case .appletv: return "Apple TV"
        case .wii: return "Wii Menu"
        case .carouselFlat: return "Carousel Flat"
        case .carousel3d: return "Carousel 3D"
        case .noir: return "Cinema Noir"
        case .xmb: return "PS XMB"
        case .retro: return "Retro CRT"
        case .nordic: return "Nordic Mist"
        }
    }

    public var subtitle: String {
        switch self {
        case .vanilla: return "Liquid Glass · Editorial"
        case .appletv: return "tvOS Top Shelf · 3D Parallax"
        case .wii: return "Classic 4×3 Channels · Wavy Dock"
        case .carouselFlat: return "Radial Icon Backdrop · Flat Dock"
        case .carousel3d: return "Radial Icon Backdrop · 3D Wheel"
        case .noir: return "Editorial Dark · Gold Accent"
        case .xmb: return "CrossMediaBar · Silk Wave"
        case .retro: return "Scanlines · Phosphor Green"
        case .nordic: return "Warm Sand · Terracotta"
        }
    }

    public var bgColor: Color {
        switch self {
        case .vanilla: return Color(red: 0.95, green: 0.95, blue: 0.97)
        case .appletv: return Color(red: 0.055, green: 0.067, blue: 0.09)
        case .wii: return Color(red: 0.91, green: 0.92, blue: 0.94)
        case .carouselFlat, .carousel3d: return Color(red: 0.024, green: 0.027, blue: 0.043)
        case .noir: return Color(red: 0.02, green: 0.02, blue: 0.025)
        case .xmb: return Color(red: 0.024, green: 0.086, blue: 0.18)
        case .retro: return Color(red: 0.02, green: 0.055, blue: 0.043)
        case .nordic: return Color(red: 0.96, green: 0.945, blue: 0.918)
        }
    }

    public var fgColor: Color {
        switch self {
        case .vanilla, .wii, .nordic: return Color(red: 0.12, green: 0.14, blue: 0.18)
        case .retro: return Color(red: 0.85, green: 1.0, blue: 0.91)
        default: return Color(red: 0.96, green: 0.97, blue: 0.99)
        }
    }

    public var accentColor: Color {
        switch self {
        case .vanilla: return Color(red: 0.07, green: 0.08, blue: 0.10)
        case .appletv, .carouselFlat, .carousel3d: return .white
        case .wii: return Color(red: 0.16, green: 0.66, blue: 0.96)
        case .noir: return Color(red: 0.96, green: 0.65, blue: 0.14)
        case .xmb: return Color(red: 0.34, green: 0.80, blue: 0.95)
        case .retro: return Color(red: 0.22, green: 1.0, blue: 0.53)
        case .nordic: return Color(red: 0.85, green: 0.42, blue: 0.26)
        }
    }
}

public struct TVAppShortcut: Identifiable, Hashable {
    public let id: String
    public let name: String
    public let category: String
    public let symbol: String
    public let schemeURL: String
    public let tint: Color
}

public final class ThemeStore: ObservableObject {
    @AppStorage("vanilla_style") public var styleKey: String = VanillaStyle.appletv.rawValue {
        didSet { objectWillChange.send() }
    }

    public var activeStyle: VanillaStyle {
        get { VanillaStyle(rawValue: styleKey) ?? .appletv }
        set { styleKey = newValue.rawValue }
    }

    public let apps: [TVAppShortcut] = [
        .init(id: "compassplate", name: "compassplate", category: "Featured Hub", symbol: "safari.fill", schemeURL: "https://play.wsgpolar.tech/beta/tv", tint: Color(red: 0.06, green: 0.28, blue: 0.32)),
        .init(id: "youtube", name: "YouTube", category: "Video", symbol: "play.rectangle.fill", schemeURL: "youtube://", tint: .red),
        .init(id: "netflix", name: "Netflix", category: "Streaming", symbol: "film.fill", schemeURL: "nflx://", tint: Color(red: 0.85, green: 0.05, blue: 0.1)),
        .init(id: "plex", name: "Plex", category: "Media Server", symbol: "play.tv.fill", schemeURL: "plex://", tint: .orange),
        .init(id: "disney", name: "Disney+", category: "Streaming", symbol: "sparkles.tv.fill", schemeURL: "disneyplus://", tint: .blue),
        .init(id: "infuse", name: "Infuse", category: "Cinema Player", symbol: "video.fill", schemeURL: "infuse://", tint: .indigo),
        .init(id: "spotify", name: "Spotify", category: "Music", symbol: "music.note", schemeURL: "spotify://", tint: .green),
        .init(id: "twitch", name: "Twitch", category: "Live", symbol: "gamecontroller.fill", schemeURL: "twitch://", tint: .purple)
    ]
}
