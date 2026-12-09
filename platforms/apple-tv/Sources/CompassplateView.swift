import SwiftUI
import AVKit

/// Native tvOS companion hub for compassplate.
/// Because tvOS does not ship a public WKWebView, native HLS/MP4 playback uses AVPlayer.
struct CompassplateView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var streamUrl = ""
    @State private var player: AVPlayer?

    var body: some View {
        ZStack {
            Color(hex: 0x071316).ignoresSafeArea()
            if let player {
                VideoPlayer(player: player)
                    .ignoresSafeArea()
            } else {
                VStack(spacing: 28) {
                    Image(systemName: "safari.fill")
                        .font(.system(size: 72))
                        .foregroundStyle(Color(hex: 0x29DFEB))
                    Text("compassplate for Apple TV")
                        .font(.system(size: 46, weight: .bold))
                        .foregroundStyle(.white)
                    Text("tvOS blocks embedded WebViews. Connect a native HLS/MP4 stream endpoint or AirPlay from compassplate on your iPhone/Mac.")
                        .font(.title3)
                        .multilineTextAlignment(.center)
                        .foregroundStyle(.white.opacity(0.75))
                        .frame(maxWidth: 920)
                    Button("Back to vanillaOS") { dismiss() }
                        .buttonStyle(.borderedProminent)
                }
                .padding(60)
            }
        }
    }
}
