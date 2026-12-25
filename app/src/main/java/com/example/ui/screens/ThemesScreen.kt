package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CounterAppearance
import com.example.ui.NaamJapperViewModel
import com.example.ui.NaamUiState
import com.example.ui.components.MiniLotusGlyph
import com.example.ui.theme.AppFontStyle
import com.example.ui.theme.BgColorSwatches
import com.example.ui.theme.ButtonColorSwatches
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.NaamThemePreset
import com.example.ui.theme.NaamThemePresets
import com.example.ui.theme.RingColorSwatches

private val MantraPresets = listOf("Radhe Radhe", "Radhe Krishna", "Hare Krishna", "Sri Radha", "Jai Sri Radhe")

@Composable
fun ThemesScreen(
    uiState: NaamUiState,
    viewModel: NaamJapperViewModel,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    val context = LocalContext.current
    val prefs = uiState.preferences

    var mantraInput by remember { mutableStateOf(prefs.mantraText) }
    var subtitleInput by remember { mutableStateOf(prefs.subtitleText) }

    LaunchedEffect(prefs.mantraText) {
        if (mantraInput != prefs.mantraText) mantraInput = prefs.mantraText
    }
    LaunchedEffect(prefs.subtitleText) {
        if (subtitleInput != prefs.subtitleText) subtitleInput = prefs.subtitleText
    }

    // Zero-permission Android Photo Picker (Google Play Policy compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.setCustomWallpaperUri(uri.toString())
            viewModel.showMessage("Custom wallpaper applied")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = "Themes & Style",
                    style = MaterialTheme.typography.headlineLarge,
                    color = tokens.textPrimary,
                )
                Text(
                    text = "Craft your serene devotional sanctuary.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textMuted,
                )
            }

            // Live mini preview banner
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.background,
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    tokens.preset.wallpaperRes?.let { res ->
                        if (prefs.customWallpaperUri.isNullOrBlank()) {
                            val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
                            AsyncImage(
                                model = res,
                                contentDescription = null,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.72f,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.mantraText,
                                style = MaterialTheme.typography.headlineLarge,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = tokens.preset.name + " · " + AppFontStyle.fromId(prefs.fontStyleId).label,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textMuted,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(tokens.surface.copy(alpha = 0.9f))
                                .border(4.dp, tokens.ringActive, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            MiniLotusGlyph(
                                color = tokens.ringActive,
                                modifier = Modifier.size(width = 24.dp, height = 14.dp),
                            )
                        }
                    }
                }
            }

            // 5 Default Theme Presets
            SectionCard(title = "Devotional Themes") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(NaamThemePresets, key = { it.id }) { preset ->
                        ThemePresetCard(
                            preset = preset,
                            selected = prefs.themeId == preset.id,
                            onClick = { viewModel.setThemeId(preset.id) },
                        )
                    }
                }
            }

            // Custom Wallpaper Picker
            SectionCard(title = "Background Wallpaper") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.buttonColor,
                            contentColor = tokens.surface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_wallpaper_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose from Gallery")
                    }

                    if (!prefs.customWallpaperUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                viewModel.setCustomWallpaperUri(null)
                                viewModel.showMessage("Reset to theme wallpaper")
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, tokens.hairline),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear custom wallpaper",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                Text(
                    text = if (!prefs.customWallpaperUri.isNullOrBlank()) {
                        "Using your selected gallery photo with a soft legibility veil."
                    } else {
                        "Uses Android Photo Picker — no storage permission needed."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textMuted,
                )
            }

            // Color customization
            SectionCard(title = "Color Palette") {
                SwatchRow(
                    label = "Background",
                    swatches = BgColorSwatches,
                    selectedColor = tokens.background,
                    onSelect = { viewModel.setCustomBgColor(it.toArgb().toLong() and 0xFFFFFFFFL) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                SwatchRow(
                    label = "Progress Ring",
                    swatches = RingColorSwatches,
                    selectedColor = tokens.ringActive,
                    onSelect = { viewModel.setCustomRingColor(it.toArgb().toLong() and 0xFFFFFFFFL) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                SwatchRow(
                    label = "Primary Button",
                    swatches = ButtonColorSwatches,
                    selectedColor = tokens.buttonColor,
                    onSelect = { viewModel.setCustomButtonColor(it.toArgb().toLong() and 0xFFFFFFFFL) },
                )
            }

            // Font style & Counter appearance
            SectionCard(title = "Font Style & Counter") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppFontStyle.entries.forEach { style ->
                        val selected = prefs.fontStyleId == style.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setFontStyleId(style.id) },
                            label = {
                                Text(
                                    text = style.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.ringTrack,
                                selectedLabelColor = tokens.textPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Counter Appearance",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CounterAppearance.entries.forEach { appearance ->
                        val selected = prefs.counterStyleId == appearance.id
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setCounterStyleId(appearance.id) },
                            label = {
                                Text(
                                    text = appearance.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.ringTrack,
                                selectedLabelColor = tokens.textPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Naam Jap text editor
            SectionCard(title = "Naam Jap Text") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MantraPresets) { preset ->
                        FilterChip(
                            selected = prefs.mantraText == preset,
                            onClick = {
                                mantraInput = preset
                                viewModel.setMantraText(preset)
                            },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.ringTrack,
                                selectedLabelColor = tokens.textPrimary,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = mantraInput,
                    onValueChange = {
                        mantraInput = it.take(32)
                        viewModel.setMantraText(mantraInput)
                    },
                    label = { Text("Main Heading") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.ringActive,
                        unfocusedBorderColor = tokens.hairline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mantra_text_input"),
                )
                OutlinedTextField(
                    value = subtitleInput,
                    onValueChange = {
                        subtitleInput = it.take(56)
                        viewModel.setSubtitleText(subtitleInput)
                    },
                    label = { Text("Devotional Subtitle") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.ringActive,
                        unfocusedBorderColor = tokens.hairline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Sensory preferences
            SectionCard(title = "Sensory Experience") {
                PreferenceSwitchRow(
                    title = "Flower Animations",
                    subtitle = "Gentle tap ripples & petal shower at 108",
                    checked = prefs.flowerAnimationEnabled,
                    onCheckedChange = viewModel::setFlowerAnimationEnabled,
                )
                PreferenceSwitchRow(
                    title = "Devotional Chime",
                    subtitle = "Soft harmonic bell on every Jap tap",
                    checked = prefs.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled,
                )
                PreferenceSwitchRow(
                    title = "Haptic Feedback",
                    subtitle = "Subtle tactile pulse when counting",
                    checked = prefs.hapticsEnabled,
                    onCheckedChange = viewModel::setHapticsEnabled,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ThemePresetCard(
    preset: NaamThemePreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalNaamTokens.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = preset.background,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) tokens.buttonColor else tokens.hairline,
        ),
        modifier = Modifier
            .width(114.dp)
            .testTag("theme_card_${preset.id}"),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(preset.background),
                contentAlignment = Alignment.Center,
            ) {
                preset.wallpaperRes?.let { res ->
                    val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
                    AsyncImage(
                        model = res,
                        contentDescription = "${preset.name} preview",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(preset.secondaryPink.copy(alpha = 0.9f))
                        .border(2.dp, preset.surface, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = preset.surface,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = preset.name,
                style = MaterialTheme.typography.labelLarge,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = preset.description,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SwatchRow(
    label: String,
    swatches: List<Color>,
    selectedColor: Color,
    onSelect: (Color) -> Unit,
) {
    val tokens = LocalNaamTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.textPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            swatches.forEach { color ->
                val isSelected = color.toArgb() == selectedColor.toArgb()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(color) }
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) tokens.textPrimary else tokens.hairline,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected color",
                            tint = if (color.red * 0.299 + color.green * 0.587 + color.blue * 0.114 > 0.65) {
                                tokens.textPrimary
                            } else {
                                tokens.surface
                            },
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val tokens = LocalNaamTokens.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = tokens.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, tokens.hairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.textPrimary,
            )
            content()
        }
    }
}

@Composable
internal fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = tokens.surface,
                checkedTrackColor = tokens.buttonColor,
                uncheckedThumbColor = tokens.textMuted,
                uncheckedTrackColor = tokens.ringTrack.copy(alpha = 0.4f),
            ),
        )
    }
}
