package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Bảng màu lấy cảm hứng từ bàn cờ tre giấy ấm, mực đỏ son (X) và mực chàm (O).
val ParchmentBackground = Color(0xFFF7F3EB)
val ParchmentSurface = Color(0xFFFFFCF6)
val ParchmentContainer = Color(0xFFEDE6D8)
val ParchmentContainerHigh = Color(0xFFE3DAC9)
val InkDark = Color(0xFF1E1A16)
val InkMuted = Color(0xFF61584C)
val WarmOutline = Color(0xFFB9AE9B)
val WarmOutlineSubtle = Color(0xFFD8D0C1)

val LacquerRed = Color(0xFFB83227)
val LacquerRedSoft = Color(0xFFFBE7E5)
val IndigoInk = Color(0xFF1D4E89)
val IndigoInkSoft = Color(0xFFE4EEF8)
val EmeraldWin = Color(0xFF1E8E5A)
val EmeraldWinSoft = Color(0xFFE0F5EA)
val AmberLastMove = Color(0xFFD9822B)
val AmberLastMoveSoft = Color(0xFFFCEFD9)

// Phiên bản tối: nền đá phiến sâu dịu mắt, giữ nguyên bản sắc đỏ son và chàm.
val NightBackground = Color(0xFF13171D)
val NightSurface = Color(0xFF1B212A)
val NightContainer = Color(0xFF232B36)
val NightContainerHigh = Color(0xFF2C3644)
val NightInk = Color(0xFFF0ECE4)
val NightInkMuted = Color(0xFFA7B0BE)
val NightOutline = Color(0xFF475466)
val NightOutlineSubtle = Color(0xFF2F3A48)

val LacquerRedDark = Color(0xFFFF7A6E)
val LacquerRedContainerDark = Color(0xFF4A201D)
val IndigoInkDark = Color(0xFF72B1F5)
val IndigoInkContainerDark = Color(0xFF1A304A)
val EmeraldWinDark = Color(0xFF4DD492)
val EmeraldWinContainerDark = Color(0xFF173D2B)
val AmberLastMoveDark = Color(0xFFF7B257)
val AmberLastMoveContainerDark = Color(0xFF453118)

@Immutable
data class CaroExtendedColors(
  val xPiece: Color,
  val xSoft: Color,
  val oPiece: Color,
  val oSoft: Color,
  val winAccent: Color,
  val winSoft: Color,
  val lastMoveAccent: Color,
  val lastMoveSoft: Color,
  val boardSurface: Color,
  val boardSurfaceEnd: Color,
  val boardGrid: Color,
  val boardBorder: Color,
  val boardCoordinate: Color,
  val boardStarPoint: Color,
)

val LightCaroColors =
  CaroExtendedColors(
    xPiece = LacquerRed,
    xSoft = LacquerRedSoft,
    oPiece = IndigoInk,
    oSoft = IndigoInkSoft,
    winAccent = EmeraldWin,
    winSoft = EmeraldWinSoft,
    lastMoveAccent = AmberLastMove,
    lastMoveSoft = AmberLastMoveSoft,
    boardSurface = Color(0xFFFFFBF2),
    boardSurfaceEnd = Color(0xFFF6EFE0),
    boardGrid = Color(0xFFC5BCAE),
    boardBorder = Color(0xFF8F7F66),
    boardCoordinate = Color(0xFF746858),
    boardStarPoint = Color(0xFF6B5D4A),
  )

val DarkCaroColors =
  CaroExtendedColors(
    xPiece = LacquerRedDark,
    xSoft = LacquerRedContainerDark,
    oPiece = IndigoInkDark,
    oSoft = IndigoInkContainerDark,
    winAccent = EmeraldWinDark,
    winSoft = EmeraldWinContainerDark,
    lastMoveAccent = AmberLastMoveDark,
    lastMoveSoft = AmberLastMoveContainerDark,
    boardSurface = Color(0xFF1D2530),
    boardSurfaceEnd = Color(0xFF171E27),
    boardGrid = Color(0xFF344152),
    boardBorder = Color(0xFF53657E),
    boardCoordinate = Color(0xFF8F9FB3),
    boardStarPoint = Color(0xFF8596AB),
  )

val LocalCaroColors = staticCompositionLocalOf { LightCaroColors }
