package com.drivenova.auto.model

import androidx.compose.ui.graphics.Color

enum class AppMode(val label: String, val subtitle: String) {
    LITE("DriveNova Lite", "Dùng ngay không cần thiết lập nâng cao"),
    PRO("DriveNova Pro", "Mở rộng danh sách app, tối ưu màn hình & kết nối")
}

enum class SplitLayoutMode(val paneCount: Int, val label: String) {
    SINGLE(1, "1 ô"),
    SPLIT_2(2, "2 ô"),
    SPLIT_3(3, "3 ô"),
    GRID_4(4, "4 ô")
}

enum class DockPosition(val label: String) {
    LEFT("Trái"),
    RIGHT("Phải"),
    TOP("Trên"),
    BOTTOM("Dưới")
}

enum class DockStyle(val label: String) {
    SOLID("Nền đặc"),
    FROSTED("Kính mờ"),
    TRANSPARENT("Trong suốt")
}

enum class ThemeSchedule(val label: String) {
    AUTO_TIME("Tự động theo giờ"),
    DARK("Luôn tối"),
    LIGHT("Luôn sáng")
}

enum class SpeedBubbleStyle(val label: String) {
    CLASSIC_CIRCLE("Tròn cổ điển"),
    SPORT_DIGITAL("Thể thao"),
    MINIMAL_PILL("Tối giản")
}

enum class ScreenAspectPreset(val label: String, val ratioText: String) {
    AUTO("Tự động", "Mặc định"),
    WIDE_16_9("Màn hình chuẩn", "16:9"),
    ULTRAWIDE_21_9("Màn hình dài", "21:9"),
    CINEMA_24_9("Màn hình siêu dài", "24:9")
}

enum class EqPreset(val label: String, val gainsMb: List<Int>) {
    BALANCED("Cân bằng", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("Tăng Bass", listOf(500, 300, 0, 100, 200)),
    VOCAL_CLEAR("Giọng nói / Chỉ đường", listOf(-100, 100, 400, 300, 100)),
    HIGHWAY("Cao tốc (Chống ồn)", listOf(300, 200, 200, 350, 400))
}

enum class AccentPalette(val label: String, val primary: Color, val secondary: Color) {
    CYAN_PULSE("Xanh Cyan", Color(0xFF00E5FF), Color(0xFF00B8D4)),
    EMERALD_DRIVE("Ngọc lục bảo", Color(0xFF10B981), Color(0xFF059669)),
    SUNSET_AMBER("Hổ phách", Color(0xFFF59E0B), Color(0xFFD97706)),
    CRIMSON_SPORT("Đỏ Thể thao", Color(0xFFEF4444), Color(0xFFDC2626)),
    VIOLET_NEON("Tím Neon", Color(0xFFA855F7), Color(0xFF7E22CE)),
    ARCTIC_SILVER("Bạc Tinh tế", Color(0xFF94A3B8), Color(0xFF64748B))
}

enum class BackgroundPreset(val label: String, val startColor: Color, val endColor: Color, val isLight: Boolean = false) {
    MIDNIGHT_CARBON("Đêm Carbon", Color(0xFF080D1A), Color(0xFF121C33)),
    DEEP_OCEAN("Đại dương sâu", Color(0xFF061A2E), Color(0xFF0F3554)),
    OBSIDIAN_SLATE("Đá Obsidian", Color(0xFF111318), Color(0xFF1F242D)),
    AURORA_NIGHT("Cực quang", Color(0xFF0B132B), Color(0xFF1C2541)),
    EMERALD_DARK("Rừng đêm", Color(0xFF061E19), Color(0xFF0F382F)),
    CRIMSON_COCKPIT("Khoang lái Đỏ", Color(0xFF1D0B12), Color(0xFF331420)),
    TITANIUM_GREY("Xám Titan", Color(0xFF1C1F24), Color(0xFF2D333B)),
    DAYLIGHT_CERAMIC("Gốm Sáng", Color(0xFFF1F5F9), Color(0xFFE2E8F0), isLight = true),
    CLOUD_SILVER("Bạc Sáng", Color(0xFFF8FAFC), Color(0xFFCBD5E1), isLight = true)
}

enum class PaneModuleType(val title: String) {
    NOVA_MAP("NovaMap Chỉ đường"),
    NOVA_TUBE("NovaTube Video & Nhạc"),
    NOVA_BROWSER("Trình duyệt Web"),
    NOVA_COMMS("Tin nhắn & Cuộc gọi"),
    APP_LAUNCHER("Kho ứng dụng")
}

data class PaneState(
    val id: Int,
    val moduleType: PaneModuleType,
    val customUrl: String? = null,
    val externalPackageName: String? = null
)

data class IncomingCallInfo(
    val callerName: String,
    val callerNumber: String,
    val isMuted: Boolean = false,
    val isActive: Boolean = false
)

data class CarMessageNotification(
    val id: Long,
    val appName: String,
    val sender: String,
    val content: String,
    val timestampText: String
)

data class InstalledAppItem(
    val label: String,
    val packageName: String
)

data class DashboardSettings(
    val appMode: AppMode = AppMode.LITE,
    val splitLayout: SplitLayoutMode = SplitLayoutMode.SPLIT_2,
    val dockPosition: DockPosition = DockPosition.LEFT,
    val dockStyle: DockStyle = DockStyle.FROSTED,
    val dockAutoHide: Boolean = false,
    val themeSchedule: ThemeSchedule = ThemeSchedule.AUTO_TIME,
    val accentPalette: AccentPalette = AccentPalette.CYAN_PULSE,
    val backgroundPreset: BackgroundPreset = BackgroundPreset.MIDNIGHT_CARBON,
    val speedBubbleEnabled: Boolean = true,
    val speedBubbleStyle: SpeedBubbleStyle = SpeedBubbleStyle.CLASSIC_CIRCLE,
    val speedLimitKmh: Int = 60,
    val eqPreset: EqPreset = EqPreset.BALANCED,
    val autoDuckOnNav: Boolean = true,
    val autoPauseOnDisconnect: Boolean = true,
    val aspectPreset: ScreenAspectPreset = ScreenAspectPreset.AUTO,
    val dimPhoneScreenMode: Boolean = false
)
