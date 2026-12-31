package com.ric.claw.lib.ui.icon

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/** Pengganti Icon Material: HugeIcons yang terdaftar digambar sebagai ikon clay. */
@Composable
fun ClayIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val asset = clayAssets[imageVector]
    if (asset == null) {
        Icon(imageVector, contentDescription, modifier, tint)
        return
    }
    Image(
        painter = painterResource(asset.res),
        contentDescription = contentDescription,
        modifier = modifier.size(24.dp).rotate(asset.rotation),
        // warna asli dipertahankan, hanya status redup (disabled) yang diikuti
        alpha = if (tint == Color.Unspecified) 1f else tint.alpha,
    )
}

@Composable
fun ClayIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) = Icon(painter, contentDescription, modifier, tint)

@Composable
fun ClayIcon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) = Icon(bitmap, contentDescription, modifier, tint)
