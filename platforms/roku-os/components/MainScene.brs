sub init()
  m.themes = GetVanillaThemes()
  m.channels = GetRokuChannels()
  m.focusIdx = 0
  m.themeIdx = LoadSavedThemeIndex()

  m.bgRect = m.top.findNode("bgRect")
  m.brandLabel = m.top.findNode("brandLabel")
  m.statusPill = m.top.findNode("statusPill")
  m.styleLabel = m.top.findNode("styleLabel")
  m.heroKicker = m.top.findNode("heroKicker")
  m.heroTitle = m.top.findNode("heroTitle")
  m.heroSub = m.top.findNode("heroSub")
  m.dockBg = m.top.findNode("dockBg")
  m.dockTiles = m.top.findNode("dockTiles")
  m.hintLabel = m.top.findNode("hintLabel")

  m.tileCards = []
  m.tileBorders = []
  m.tileLabels = []

  for i = 0 to m.channels.count() - 1
    ch = m.channels[i]
    x = i * 284

    border = CreateObject("roSGNode", "Rectangle")
    border.translation = [x - 5, -5]
    border.width = 266
    border.height = 170
    border.color = "0xFFFFFF00"
    m.dockTiles.appendChild(border)
    m.tileBorders.push(border)

    card = CreateObject("roSGNode", "Rectangle")
    card.translation = [x, 0]
    card.width = 256
    card.height = 160
    card.color = ch.tint
    m.dockTiles.appendChild(card)
    m.tileCards.push(card)

    lbl = CreateObject("roSGNode", "Label")
    lbl.text = ch.name
    lbl.translation = [x + 16, 62]
    lbl.width = 224
    lbl.horizAlign = "center"
    lbl.font = "font:MediumBoldSystemFont"
    lbl.color = "0xFFFFFFFF"
    m.dockTiles.appendChild(lbl)
    m.tileLabels.push(lbl)
  end for

  ApplyTheme()
  UpdateFocus()
  m.top.setFocus(true)
end sub

function LoadSavedThemeIndex() as integer
  sec = CreateObject("roRegistrySection", "vanillaOS")
  if sec.exists("styleIdx")
    idx = val(sec.read("styleIdx"))
    if idx >= 0 and idx < m.themes.count() then return idx
  end if
  return 0
end function

sub SaveThemeIndex(idx as integer)
  sec = CreateObject("roRegistrySection", "vanillaOS")
  sec.write("styleIdx", idx.toStr())
  sec.flush()
end sub

sub ApplyTheme()
  t = m.themes[m.themeIdx]
  m.bgRect.color = t.bg
  m.brandLabel.color = t.fg
  m.statusPill.color = t.dock
  m.styleLabel.text = ucase(t.name)
  m.styleLabel.color = t.fg
  m.heroKicker.color = t.dim
  m.heroTitle.color = t.fg
  m.heroSub.color = t.dim
  m.dockBg.color = t.dock
  m.hintLabel.color = t.dim
  UpdateFocus()
end sub

sub UpdateFocus()
  t = m.themes[m.themeIdx]
  ch = m.channels[m.focusIdx]
  m.heroKicker.text = ch.cat
  m.heroTitle.text = ch.name
  m.heroSub.text = t.name + "  ·  " + t.sub

  for i = 0 to m.tileCards.count() - 1
    if i = m.focusIdx
      m.tileBorders[i].color = t.accent
      m.tileBorders[i].translation = [i * 284 - 6, -16]
      m.tileCards[i].translation = [i * 284, -10]
      m.tileLabels[i].translation = [i * 284 + 16, 52]
    else
      m.tileBorders[i].color = "0x00000000"
      m.tileBorders[i].translation = [i * 284 - 5, -5]
      m.tileCards[i].translation = [i * 284, 0]
      m.tileLabels[i].translation = [i * 284 + 16, 62]
    end if
  end for
end sub

sub LaunchChannel(ch as object)
  ' Launch installed Roku channel via local External Control Protocol (ECP)
  url = "http://127.0.0.1:8060/launch/" + ch.id
  xfer = CreateObject("roUrlTransfer")
  xfer.setUrl(url)
  xfer.postFromString("")
end sub

function onKeyEvent(key as string, press as boolean) as boolean
  if not press then return false
  if key = "left"
    if m.focusIdx > 0 then m.focusIdx = m.focusIdx - 1
    UpdateFocus()
    return true
  else if key = "right"
    if m.focusIdx < m.channels.count() - 1 then m.focusIdx = m.focusIdx + 1
    UpdateFocus()
    return true
  else if key = "options" or key = "replay"
    m.themeIdx = (m.themeIdx + 1) mod m.themes.count()
    SaveThemeIndex(m.themeIdx)
    ApplyTheme()
    return true
  else if key = "OK"
    LaunchChannel(m.channels[m.focusIdx])
    return true
  end if
  return false
end function
