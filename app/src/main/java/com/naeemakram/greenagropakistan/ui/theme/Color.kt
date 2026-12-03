package com.naeemakram.greenagropakistan.ui.theme

import androidx.compose.ui.graphics.Color

// ── Backgrounds ──
val BgScreen   = Color(0xFFFFFFFF)   // pure white screen background
val BgCard     = Color(0xFFF0F4FF)   // very light blue card background
val BgInput    = Color(0xFFEEF4FF)   // light blue input field background
val BgHeader   = Color(0xFF1565C0)   // dark blue header

// ── Blue shades ──
val BluePrimary  = Color(0xFF1565C0) // dark blue — buttons, header, active tabs
val BlueMedium   = Color(0xFF1976D2) // medium blue — secondary elements
val BlueLight    = Color(0xFF42A5F5) // light blue — icons, active borders
val BluePale     = Color(0xFFBBDEFB) // very light blue — inactive borders, dividers
val BlueAccent   = Color(0xFF0D47A1) // deeper blue — pressed states

// ── Text ──
val TextPrim   = Color(0xFF0D1B2E)   // near-black — main text
val TextSec    = Color(0xFF1A3A5C)   // dark blue-grey — secondary text
val TextMuted  = Color(0xFF5B7FA6)   // muted blue — labels, hints
val Placeholdr = Color(0xFF90B4D4)   // placeholder text

// ── Borders ──
val BorderMute = Color(0xFFBBDEFB)   // soft blue border
val BorderAcc  = Color(0xFF64B5F6)   // active/focused border

// ── Status colors ──
val DangerRed  = Color(0xFFD32F2F)   // red — deduction amount
val DangerBg   = Color(0xFFFFEBEE)   // light red background for warning
val WarnOrange = Color(0xFFE65100)   // orange — net weight / warning text
val SuccessGrn = Color(0xFF2E7D32)   // green — positive indicators

// ── White ──
val White      = Color(0xFFFFFFFF)

// ── Receipt (white card with blue accents) ──
val PaperBg    = Color(0xFFFFFFFF)   // white receipt background
val PaperBord  = Color(0xFFBBDEFB)   // light blue receipt border
val PaperText  = Color(0xFF0D1B2E)   // dark text on receipt
val PaperMuted = Color(0xFF5B7FA6)   // muted blue labels on receipt
val PaperLine  = Color(0xFFDDEAFF)   // light blue divider lines
val PaperBadge = Color(0xFFE3F2FD)   // light blue badge background
val PayoutBg   = Color(0xFFE3F2FD)   // light blue payout box
val PayoutBord = Color(0xFF1565C0)   // dark blue payout box border
val PayoutText = Color(0xFF0D47A1)   // dark blue payout amount text

// ── Compatibility Aliases ──
val BgDeep     = BgScreen
val Amber      = BluePrimary
val AmberDim   = BlueMedium
val AmberDark  = BlueAccent
val BlackDeep  = Color(0xFF0D1B2E)
