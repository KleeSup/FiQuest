package com.github.kleesup.figame.assets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import kotlin.math.sqrt

fun createSingleColorDrawable(color: Color, width: Int = 1, height: Int = 1) : TextureRegionDrawable{
    val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
    pixmap.setColor(color)
    pixmap.fill()
    return TextureRegionDrawable(Texture(pixmap))
}

fun createSpotGradientTexture(
    width: Int,
    height: Int,
    mainColor: Color,
    spotColor: Color,
    spotX: Float, //0..1f (left -> right)
    spotY: Float  //0..1f (top -> bottom)
): Texture {

    val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)

    val spotPx = (spotX * (width - 1)).coerceIn(0f, (width - 1).toFloat())
    val spotPy = (spotY * (height - 1)).coerceIn(0f, (height - 1).toFloat())

    val maxDist = sqrt(
        (width * width + height * height).toDouble()
    ).toFloat()

    for (y in 0 until height) {
        for (x in 0 until width) {

            val dx = x - spotPx
            val dy = y - spotPy
            val dist = sqrt((dx * dx + dy * dy).toDouble()).toFloat()

            val t = (dist / maxDist).coerceIn(0f, 1f)

            val r = spotColor.r + (mainColor.r - spotColor.r) * t
            val g = spotColor.g + (mainColor.g - spotColor.g) * t
            val b = spotColor.b + (mainColor.b - spotColor.b) * t

            pixmap.setColor(r, g, b, 1f)
            pixmap.drawPixel(x, y)
        }
    }

    val texture = Texture(pixmap)
    pixmap.dispose()
    return texture
}

