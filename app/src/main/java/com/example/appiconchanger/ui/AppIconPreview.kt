package com.example.appiconchanger.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.appiconchanger.R
import com.example.appiconchanger.icon.AppIcon

/** İkonun UI'da gösterilmesi için gereken kaynaklar. Domain'deki [AppIcon] Android kaynaklarından bağımsız kalır. */
data class AppIconPreview(
    @param:DrawableRes val background: Int,
    @param:DrawableRes val foreground: Int,
    @param:StringRes val label: Int,
)

/** `when` exhaustive: yeni bir [AppIcon] eklenince burası derlenmez, önizleme unutulamaz. */
val AppIcon.preview: AppIconPreview
    get() = when (this) {
        AppIcon.Default -> AppIconPreview(
            background = R.drawable.ic_launcher_default_background,
            foreground = R.drawable.ic_launcher_default_foreground,
            label = R.string.icon_default,
        )
        AppIcon.Birthday -> AppIconPreview(
            background = R.drawable.ic_launcher_birthday_background,
            foreground = R.drawable.ic_launcher_birthday_foreground,
            label = R.string.icon_birthday,
        )
    }

/**
 * Adaptive icon'u launcher'daki gibi çizer.
 * (painterResource `<adaptive-icon>` XML'ini çizemez; katmanları ayrı ayrı çiziyoruz.)
 * Katmanlar 108dp, launcher maskesi ortadaki 72dp'yi gösterir → 108/72 = 1.5x büyütüp kırpıyoruz.
 */
@Composable
fun AppIconImage(
    icon: AppIcon,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val preview = icon.preview
    Box(
        modifier = modifier.size(size).clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val layerSize = size * 1.5f
        Image(painterResource(preview.background), contentDescription = null, modifier = Modifier.requiredSize(layerSize))
        Image(painterResource(preview.foreground), contentDescription = null, modifier = Modifier.requiredSize(layerSize))
    }
}
