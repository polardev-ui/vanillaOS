' Canonical 9 vanillaOS styles for Roku SceneGraph (1920x1080 FHD)
function GetVanillaThemes() as object
  return [
    { key: "appletv",       name: "Apple TV",      sub: "tvOS Top Shelf · 3D Parallax",  bg: "0x0E1117FF", dock: "0x262B36CC", card: "0x232936FF", fg: "0xF5F7FAFF", dim: "0x9EA8BCFF", accent: "0xF5F7FAFF", accentText: "0x14171FFF" },
    { key: "vanilla",       name: "vanillaOS",     sub: "Liquid Glass · Editorial",      bg: "0xF2F3F7FF", dock: "0xFFFFFFCC", card: "0xFFFFFFFF", fg: "0x0C0D12FF", dim: "0x686D7CFF", accent: "0x11131AFF", accentText: "0xFFFFFFFF" },
    { key: "wii",           name: "Wii Menu",      sub: "Classic Channels · Wavy Dock",  bg: "0xE8EAEEFF", dock: "0xD6DCE6EE", card: "0xFFFFFFFF", fg: "0x2E3642FF", dim: "0x6E7B8DFF", accent: "0x28A9F4FF", accentText: "0xFFFFFFFF" },
    { key: "carousel_flat", name: "Carousel Flat", sub: "Radial Backdrop · Flat Dock",   bg: "0x06070BFF", dock: "0x141720AA", card: "0x181C28FF", fg: "0xF5F7FCFF", dim: "0x969EB2FF", accent: "0xF2F5FAFF", accentText: "0x0A0C12FF" },
    { key: "carousel_3d",   name: "Carousel 3D",   sub: "Radial Backdrop · 3D Wheel",    bg: "0x06070BFF", dock: "0x141720AA", card: "0x181C28FF", fg: "0xF5F7FCFF", dim: "0x969EB2FF", accent: "0xF2F5FAFF", accentText: "0x0A0C12FF" },
    { key: "noir",          name: "Cinema Noir",   sub: "Editorial Dark · Gold Accent",  bg: "0x050506FF", dock: "0x121216EE", card: "0x151519FF", fg: "0xF4F1EAFF", dim: "0x8E887EFF", accent: "0xF5A623FF", accentText: "0x0A0804FF" },
    { key: "xmb",           name: "PS XMB",        sub: "CrossMediaBar · Silk Wave",     bg: "0x06162EFF", dock: "0x0B2545CC", card: "0x103058FF", fg: "0xF2F9FFFF", dim: "0x8EC5E8FF", accent: "0x56CCF2FF", accentText: "0x041426FF" },
    { key: "retro",         name: "Retro CRT",     sub: "Scanlines · Phosphor Green",    bg: "0x050E0BFF", dock: "0x0A1A15EE", card: "0x0C221BFF", fg: "0xD8FFE8FF", dim: "0x5BB882FF", accent: "0x39FF88FF", accentText: "0x04120BFF" },
    { key: "nordic",        name: "Nordic Mist",   sub: "Warm Sand · Terracotta",        bg: "0xF5F1EAFF", dock: "0xFCFBF8DD", card: "0xFCFBF8FF", fg: "0x232523FF", dim: "0x7B766EFF", accent: "0xD96B43FF", accentText: "0xFFFFFFFF" }
  ]
end function

function GetRokuChannels() as object
  return [
    { id: "837",           name: "YouTube",     cat: "VIDEO",        tint: "0xDC2626FF" },
    { id: "12",            name: "Netflix",     cat: "STREAMING",    tint: "0xB91C1CFF" },
    { id: "13",            name: "Prime Video", cat: "STREAMING",    tint: "0x0284C7FF" },
    { id: "291097",        name: "Disney+",     cat: "STREAMING",    tint: "0x1D4ED8FF" },
    { id: "13535",         name: "Plex",        cat: "MEDIA SERVER", tint: "0xD97706FF" },
    { id: "tvinput.hdmi1", name: "HDMI 1",      cat: "TV INPUT",     tint: "0x334155FF" }
  ]
end function
