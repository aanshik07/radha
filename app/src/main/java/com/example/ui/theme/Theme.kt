package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.R

@Immutable
data class NaamThemePreset(
    val id: String,
    val name: String,
    val description: String,
    val background: Color,
    val surface: Color,
    val primaryPink: Color,
    val secondaryPink: Color,
    val ringTrack: Color,
    val onBackground: Color,
    val onSurfaceMuted: Color,
    @param:DrawableRes val wallpaperRes: Int?,
)

val NaamThemePresets: List<NaamThemePreset> = listOf(
    NaamThemePreset(
        id = "rose_garden",
        name = "Rose Garden",
        description = "Blush pink & warm cream",
        background = WarmCream,
        surface = IvoryCream,
        primaryPink = SoftBlushPink,
        secondaryPink = RosePink,
        ringTrack = PaleRose,
        onBackground = WarmBrown,
        onSurfaceMuted = MutedBrown,
        wallpaperRes = R.drawable.img_bg_rose_garden_1798203357124,
    ),
    NaamThemePreset(
        id = "radha_prem",
        name = "Radha Prem",
        description = "Lotus floral devotional",
        background = RadhaIvory,
        surface = RadhaSurface,
        primaryPink = RadhaBlush,
        secondaryPink = RadhaRose,
        ringTrack = RadhaRing,
        onBackground = RadhaEspresso,
        onSurfaceMuted = MutedBrown,
        wallpaperRes = R.drawable.img_bg_radha_prem_1798203357882,
    ),
    NaamThemePreset(
        id = "lotus_cream",
        name = "Lotus Cream",
        description = "Minimal cream & beige",
        background = LotusParchment,
        surface = LotusSurface,
        primaryPink = LotusDustyBlush,
        secondaryPink = LotusRosewood,
        ringTrack = LotusRing,
        onBackground = LotusUmber,
        onSurfaceMuted = MutedBrown,
        wallpaperRes = R.drawable.img_bg_lotus_cream_1798203358536,
    ),
    NaamThemePreset(
        id = "vrindavan",
        name = "Vrindavan",
        description = "Pastel lavender & pink",
        background = VrindavanBg,
        surface = VrindavanSurface,
        primaryPink = VrindavanLavender,
        secondaryPink = VrindavanOrchid,
        ringTrack = VrindavanRing,
        onBackground = VrindavanPlum,
        onSurfaceMuted = Color(0xFF7B6F82),
        wallpaperRes = R.drawable.img_bg_vrindavan_1798203357759,
    ),
    NaamThemePreset(
        id = "pure_minimal",
        name = "Pure Minimal",
        description = "Plain cream & soft ring",
        background = WarmCream,
        surface = IvoryCream,
        primaryPink = SoftBlushPink,
        secondaryPink = RosePink,
        ringTrack = PaleRose,
        onBackground = WarmBrown,
        onSurfaceMuted = MutedBrown,
        wallpaperRes = null,
    ),
)

@Immutable
data class NaamVisualTokens(
    val preset: NaamThemePreset,
    val background: Color,
    val surface: Color,
    val ringActive: Color,
    val ringTrack: Color,
    val buttonColor: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val goldAccent: Color,
    val hairline: Color,
    val fontStyle: AppFontStyle,
)

val LocalNaamTokens = staticCompositionLocalOf {
    val defaultPreset = NaamThemePresets.first()
    NaamVisualTokens(
        preset = defaultPreset,
        background = defaultPreset.background,
        surface = defaultPreset.surface,
        ringActive = defaultPreset.secondaryPink,
        ringTrack = defaultPreset.ringTrack,
        buttonColor = defaultPreset.secondaryPink,
        textPrimary = defaultPreset.onBackground,
        textMuted = defaultPreset.onSurfaceMuted,
        goldAccent = SoftGold,
        hairline = HairlineBlush,
        fontStyle = AppFontStyle.SERIF_ELEGANT,
    )
}

private val NaamShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NaamJapperTheme(
    themeId: String = "rose_garden",
    fontStyleId: String = "serif_elegant",
    customBgHex: Long? = null,
    customRingHex: Long? = null,
    customButtonHex: Long? = null,
    content: @Composable () -> Unit,
) {
    val preset = NaamThemePresets.firstOrNull { it.id == themeId } ?: NaamThemePresets.first()
    val fontStyle = AppFontStyle.fromId(fontStyleId)
    val bgColor = customBgHex?.let { Color(it.toInt()) } ?: preset.background
    val ringColor = customRingHex?.let { Color(it.toInt()) } ?: preset.secondaryPink
    val buttonColor = customButtonHex?.let { Color(it.toInt()) } ?: preset.secondaryPink
    val tokens = NaamVisualTokens(
        preset = preset,
        background = bgColor,
        surface = preset.surface,
        ringActive = ringColor,
        ringTrack = preset.ringTrack,
        buttonColor = buttonColor,
        textPrimary = preset.onBackground,
        textMuted = preset.onSurfaceMuted,
        goldAccent = SoftGold,
        hairline = HairlineBlush,
        fontStyle = fontStyle,
    )

    val colorScheme = lightColorScheme(
        primary = buttonColor,
        onPrimary = IvoryCream,
        primaryContainer = preset.ringTrack,
        onPrimaryContainer = preset.onBackground,
        secondary = preset.primaryPink,
        onSecondary = preset.onBackground,
        secondaryContainer = preset.ringTrack.copy(alpha = 0.7f),
        onSecondaryContainer = preset.onBackground,
        tertiary = SoftGold,
        onTertiary = IvoryCream,
        background = bgColor,
        onBackground = preset.onBackground,
        surface = preset.surface,
        onSurface = preset.onBackground,
        surfaceVariant = preset.ringTrack.copy(alpha = 0.45f),
        onSurfaceVariant = preset.onSurfaceMuted,
        outline = preset.primaryPink.copy(alpha = 0.55f),
        outlineVariant = HairlineBlush,
    )

    CompositionLocalProvider(LocalNaamTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(fontStyle),
            shapes = NaamShapes,
            content = content,
        )
    }
}

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    NaamJapperTheme(content = content)
}
