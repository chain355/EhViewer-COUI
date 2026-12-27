package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.COUIIcons

private fun icon(name: String, path: String): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(path).toNodes(),
    fill = SolidColor(Color.Black),
).build()

private const val PLUS = "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"
private const val X = "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z"
private const val BACK = "M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z"
private const val NEXT = "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z"
private const val SEARCH = "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zm-6,0C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z"
private const val TRASH = "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z"
private const val PENCIL = "M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z"
private const val COPY = "M16,1H4c-1.1,0 -2,0.9 -2,2v14h2V3h12V1zm3,4H8c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h11c1.1,0 2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2zm0,16H8V7h11v14z"
private const val HEART = "M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z"
private const val FILTER = "M10,18h4v-2h-4v2zM3,6v2h18V6H3zm3,7h12v-2H6v2z"
private const val FOLDER = "M10,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2h-8l-2,-2z"
private const val GRID = "M4,8h4V4H4v4zm6,12h4v-4h-4v4zm0,-6h4v-4h-4v4zm6,6h4v-4h-4v4zm-6,-12v4h4V4h-4zm6,0v4h4V4h-4zM4,14h4v-4H4v4zm0,6h4v-4H4v4z"
private const val LIST = "M3,13h2v-2H3v2zm0,4h2v-2H3v2zm0,-8h2V7H3v2zm4,4h14v-2H7v2zm0,4h14v-2H7v2zM7,7v2h14V7H7z"
private const val IMAGE = "M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2zM8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z"
private const val INFO = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zm1,15h-2v-6h2v6zm0,-8h-2V7h2v2z"
private const val HELP = "M11,18h2v-2h-2v2zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zm1,15h-2v-2h2v2zm2.07,-7.75l-0.9,0.92C13.45,10.9 13,11.5 13,13h-2v-0.5c0,-1.1 0.45,-2.1 1.17,-2.83l1.24,-1.26c0.37,-0.36 0.59,-0.86 0.59,-1.41 0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2H8c0,-2.21 1.79,-4 4,-4s4,1.79 4,4c0,0.88 -0.36,1.68 -0.93,2.25z"
private const val DOWNLOAD = "M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H5z"
private const val LOCK = "M18,8h-1V6c0,-2.76 -2.24,-5 -5,-5S7,3.24 7,6v2H6c-1.1,0 -2,0.9 -2,2v10c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V10c0,-1.1 -0.9,-2 -2,-2zM12,17c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2zM15.1,8H8.9V6c0,-1.71 1.39,-3.1 3.1,-3.1 1.71,0 3.1,1.39 3.1,3.1v2z"
private const val DOTS = "M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zm0,2c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zm0,6c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z"
private const val CHECK = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zm-2,15l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z"
private const val PLAY = "M8,5v14l11,-7z"
private const val PAUSE = "M6,19h4V5H6v14zm8,-14v14h4V5h-4z"
private const val CLOCK = "M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zm-1,5v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z"
private const val REFRESH = "M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z"
private const val USER = "M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zm0,2c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z"
private const val EYE = "M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zm0,-8c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z"
private const val EYE_OFF = "M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z"
private const val SHARE = "M18,16.08c-0.76,0 -1.44,0.3 -1.96,0.77L8.91,12.7c0.05,-0.23 0.09,-0.46 0.09,-0.7s-0.04,-0.47 -0.09,-0.7l7.05,-4.11c0.54,0.5 1.25,0.81 2.04,0.81 1.66,0 3,-1.34 3,-3s-1.34,-3 -3,-3 -3,1.34 -3,3c0,0.24 0.04,0.47 0.09,0.7L8.04,9.81C7.5,9.31 6.79,9 6,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3c0.79,0 1.5,-0.31 2.04,-0.81l7.12,4.16c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.61 1.31,2.92 2.92,2.92s2.92,-1.31 2.92,-2.92 -1.31,-2.92 -2.92,-2.92z"
private const val SEND = "M2.01,21L23,12 2.01,3 2,10l15,2 -15,2z"
private const val SETTINGS = "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94 0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61l-2.01,-1.58zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6 3.6,1.62 3.6,3.6 -1.62,3.6 -3.6,3.6z"
private const val SORT = "M3,18h6v-2H3v2zM3,6v2h18V6H3zm0,7h12v-2H3v2z"
private const val REPLY = "M10,9V5l-7,7 7,7v-4.1c5,0 8.5,1.6 11,5.1 -1,-5 -4,-10 -11,-11z"
private const val RING = "M12,2a10,10 0 1,0 0,20a10,10 0 1,0 0,-20zM12,4a8,8 0 1,1 0,16a8,8 0 1,1 0,-16z"
private const val MOON = "M12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9 9,-4.03 9,-9c0,-0.46 -0.04,-0.92 -0.1,-1.36 -0.98,1.37 -2.58,2.26 -4.4,2.26 -2.98,0 -5.4,-2.42 -5.4,-5.4 0,-1.81 0.89,-3.42 2.26,-4.4C12.92,3.04 12.46,3 12,3z"
private const val TUNE = "M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z"

private const val SIDEBAR = "M3,5v14h18V5H3zm2,2h4v10H5V7zm6,0h8v3h-8V7zm0,5h8v2h-8v-2zm0,4h8v1h-8v-1z"
private const val HORIZONTAL_SPLIT = "M3,5h18v6H3V5zm0,8h18v6H3v-6z"
private const val VERTICAL_SPLIT = "M5,3h6v18H5V3zm8,0h6v18h-6V3z"
private const val STORE = "M19,6h-2c0,-2.76 -2.24,-5 -5,-5S7,3.24 7,6H5c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2zm-7,-3c1.66,0 3,1.34 3,3H9c0,-1.66 1.34,-3 3,-3zm7,17H5V8h14v12z"
private const val NOTES = "M14,2H6c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V8l-6,-6zm2,16H8v-2h8v2zm0,-4H8v-2h8v2zm-3,-5V3.5L18.5,9H13z"
private const val TIMER = "M15,1H9v2h6V1zm-4,9h2v6h-2V10zm8.03,-3.61l1.42,-1.42c-0.43,-0.5 -0.9,-0.96 -1.41,-1.42L17.62,2.5c-2.2,-1.6 -5.1,-1.6 -7.3,0 -2.2,1.6 -2.2,5.1 0,6.7 2.2,1.6 5.1,1.6 7.3,0 0.51,-0.37 0.98,-0.83 1.41,-1.33zM12,19c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z"
private const val THEME_FILL = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z"
private const val BACKGROUND = "M4,4h16v16H4V4zm2,2v10l3,-4 2,2.5 3,-4 4,5.5V6H6z"
private const val MESSAGES = "M20,2H4c-1.1,0 -2,0.9 -2,2v18l4,-4h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zm0,14H5.17L4,17.17V4h16v12z"
private const val ALARM = "M12,4c-4.42,0 -8,3.58 -8,8s3.58,8 8,8 8,-3.58 8,-8 -3.58,-8 -8,-8zm0,14c-3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6 6,2.69 6,6 -2.69,6 -6,6zm1,-9h-2v5l4.25,2.52 1,-1.73 -3.25,-1.93V9zM7.88,3.39L6.6,1.86 2,5.71l1.29,1.53 4.59,-3.85zM22,5.72l-4.6,-3.86 -1.29,1.53 4.6,3.86L22,5.72z"
private const val HOME = "M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z"
private const val LINK = "M3.9,12c0,-1.71 1.39,-3.1 3.1,-3.1h4V7H7c-2.76,0 -5,2.24 -5,5s2.24,5 5,5h4v-1.9H7c-1.71,0 -3.1,-1.39 -3.1,-3.1zM8,13h8v-2H8v2zm9,-6h-4v1.9h4c1.71,0 3.1,1.39 3.1,3.1s-1.39,3.1 -3.1,3.1h-4V17h4c2.76,0 5,-2.24 5,-5s-2.24,-5 -5,-5z"
private const val FILE = "M14,2H6c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V8l-6,-6zm4,18H6V4h7v5h5v11z"
private const val LAYERS = "M12,2L2,7l10,5 10,-5 -10,-5zm0,12.5L2,9.5v2L12,16.5l10,-5v-2L12,14.5zm0,4L2,13.5v2L12,20.5l10,-5v-2L12,18.5z"
private const val IMPORT = "M9,16h6v-6h4l-7,-7 -7,7h4zM5,18h14v2H5z"
private const val SCAN = "M4,4h4V2H2v6h2V4zm12,-2v2h4v4h2V2h-6zM6,18H4v-4H2v6h6v-2zm14,-4h2v6h-6v-2h4v-4zM4,11h16v2H4z"
private const val STOPWATCH = "M15,1H9v2h6V1zm-4,9h2v6h-2V10zm8.03,-3.61l1.42,-1.42c-0.43,-0.5 -0.9,-0.96 -1.41,-1.42L17.62,2.5c-2.2,-1.6 -5.1,-1.6 -7.3,0 -2.2,1.6 -2.2,5.1 0,6.7 2.2,1.6 5.1,1.6 7.3,0 0.51,-0.37 0.98,-0.83 1.41,-1.33zM12,19c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z"
private const val TRANSLATE = "M12.87,15.07l-2.54,-2.51 0.03,-0.03c1.74,-1.94 2.98,-4.17 3.71,-6.53H17V4h-7V2H8v2H1v1.99h11.17C11.5,7.92 10.44,9.75 9,11.35 8.07,10.32 7.3,9.19 6.69,8h-2c0.73,1.63 1.73,3.17 2.98,4.56l-5.09,5.02L4,19l5,-5 3.11,3.11 0.76,-2.04zM18.5,10h-2L12,22h2l1.12,-3h4.75L21,22h2l-4.5,-12zm-2.62,7l1.62,-4.33L19.12,17h-3.24z"
private const val PHOTOS = "M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2zM8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z"
private const val REPORT = "M14.4,6L14,4H5v17h2v-7h5.6l0.4,2h7V6z"
private const val SCREEN_CAPTURE = "M21,3H3c-1.1,0 -2,0.9 -2,2v11c0,1.1 0.9,2 2,2h4v2h10v-2h4c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zm0,13H3V5h18v11z"

val COUIIcons.Add: ImageVector get() = icon("add", PLUS)
val COUIIcons.Back: ImageVector get() = icon("back", BACK)
val COUIIcons.Blocklist: ImageVector get() = icon("blocklist", RING)
val COUIIcons.ChevronForward: ImageVector get() = icon("chevron", NEXT)
val COUIIcons.Close: ImageVector get() = icon("close", X)
val COUIIcons.Contacts: ImageVector get() = icon("contacts", USER)
val COUIIcons.Copy: ImageVector get() = icon("copy", COPY)
val COUIIcons.Create: ImageVector get() = icon("create", PENCIL)
val COUIIcons.Delete: ImageVector get() = icon("delete", TRASH)
val COUIIcons.Download: ImageVector get() = icon("download", DOWNLOAD)
val COUIIcons.Edit: ImageVector get() = icon("edit", PENCIL)
val COUIIcons.Favorites: ImageVector get() = icon("favorites", HEART)
val COUIIcons.FavoritesFill: ImageVector get() = icon("favorites_fill", HEART)
val COUIIcons.FileDownloads: ImageVector get() = icon("file_downloads", DOWNLOAD)
val COUIIcons.Filter: ImageVector get() = icon("filter", FILTER)
val COUIIcons.Folder: ImageVector get() = icon("folder", FOLDER)
val COUIIcons.GridView: ImageVector get() = icon("grid", GRID)
val COUIIcons.Help: ImageVector get() = icon("help", HELP)
val COUIIcons.Hide: ImageVector get() = icon("hide", EYE_OFF)
val COUIIcons.Image: ImageVector get() = icon("image", IMAGE)
val COUIIcons.Info: ImageVector get() = icon("info", INFO)
val COUIIcons.ListView: ImageVector get() = icon("list", LIST)
val COUIIcons.Lock: ImageVector get() = icon("lock", LOCK)
val COUIIcons.More: ImageVector get() = icon("more", DOTS)
val COUIIcons.MoveFile: ImageVector get() = icon("move_file", DOWNLOAD)
val COUIIcons.Ok: ImageVector get() = icon("ok", CHECK)
val COUIIcons.Pause: ImageVector get() = icon("pause", PAUSE)
val COUIIcons.Play: ImageVector get() = icon("play", PLAY)
val COUIIcons.Recent: ImageVector get() = icon("recent", CLOCK)
val COUIIcons.Refresh: ImageVector get() = icon("refresh", REFRESH)
val COUIIcons.RemoveContact: ImageVector get() = icon("remove_contact", USER)
val COUIIcons.Reply: ImageVector get() = icon("reply", REPLY)
val COUIIcons.Reset: ImageVector get() = icon("reset", REFRESH)
val COUIIcons.Search: ImageVector get() = icon("search", SEARCH)
val COUIIcons.SelectAll: ImageVector get() = icon("select_all", CHECK)
val COUIIcons.Send: ImageVector get() = icon("send", SEND)
val COUIIcons.Settings: ImageVector get() = icon("settings", SETTINGS)
val COUIIcons.Share: ImageVector get() = icon("share", SHARE)
val COUIIcons.Show: ImageVector get() = icon("show", EYE)
val COUIIcons.Sort: ImageVector get() = icon("sort", SORT)
val COUIIcons.Theme: ImageVector get() = icon("theme", MOON)
val COUIIcons.Tune: ImageVector get() = icon("tune", TUNE)

val COUIIcons.Sidebar: ImageVector get() = icon("sidebar", SIDEBAR)
val COUIIcons.HorizontalSplit: ImageVector get() = icon("horizontal_split", HORIZONTAL_SPLIT)
val COUIIcons.VerticalSplit: ImageVector get() = icon("vertical_split", VERTICAL_SPLIT)
val COUIIcons.Store: ImageVector get() = icon("store", STORE)
val COUIIcons.Notes: ImageVector get() = icon("notes", NOTES)
val COUIIcons.Timer: ImageVector get() = icon("timer", TIMER)
val COUIIcons.ThemeFill: ImageVector get() = icon("theme_fill", THEME_FILL)
val COUIIcons.Background: ImageVector get() = icon("background", BACKGROUND)
val COUIIcons.Messages: ImageVector get() = icon("messages", MESSAGES)
val COUIIcons.Alarm: ImageVector get() = icon("alarm", ALARM)
val COUIIcons.Home: ImageVector get() = icon("home", HOME)
val COUIIcons.Link: ImageVector get() = icon("link", LINK)
val COUIIcons.File: ImageVector get() = icon("file", FILE)
val COUIIcons.Layers: ImageVector get() = icon("layers", LAYERS)
val COUIIcons.Import: ImageVector get() = icon("import", IMPORT)
val COUIIcons.Scan: ImageVector get() = icon("scan", SCAN)
val COUIIcons.Stopwatch: ImageVector get() = icon("stopwatch", STOPWATCH)
val COUIIcons.Translate: ImageVector get() = icon("translate", TRANSLATE)
val COUIIcons.Photos: ImageVector get() = icon("photos", PHOTOS)
val COUIIcons.Report: ImageVector get() = icon("report", REPORT)
val COUIIcons.ScreenCapture: ImageVector get() = icon("screen_capture", SCREEN_CAPTURE)

private const val UPDATE = "M21,10.12h-6.78l2.74,-2.73c-0.47,-0.47 -1,-0.88 -1.58,-1.2C15.32,6.08 14.67,6 14,6c-2.76,0 -5,2.24 -5,5H7c0,-3.87 3.13,-7 7,-7 1.01,0 1.98,0.22 2.85,0.6 0.87,0.38 1.66,0.92 2.33,1.59L21,4.5V10.12zM7.5,13.5h6.78l-2.74,2.73c0.47,0.47 1,0.88 1.58,1.2 0.94,0.52 1.59,0.6 2.26,0.6 2.76,0 5,-2.24 5,-5h2c0,3.87 -3.13,7 -7,7 -1.01,0 -1.98,-0.22 -2.85,-0.6 -0.87,-0.38 -1.66,-0.92 -2.33,-1.59L7.5,20V13.5z"
val COUIIcons.Update: ImageVector get() = icon("update", UPDATE)
