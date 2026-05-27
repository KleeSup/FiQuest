package com.github.kleesup.figame.render

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.MathUtils
import kotlin.math.sin

class ColorPulsation(private val goalColor: Color, var speed: Float = 3f) {

    companion object{

        fun forGold() = ColorPulsation(Color(1f, 0.84f, 0f, 1f))

    }

    private var pulseTime = 0f

    fun reset() {
        pulseTime = 0f
    }

    fun update(delta: Float): Color {
        pulseTime += delta
        // Sine oscillates -1..1, remap to 0..1
        val t = (sin(pulseTime * speed) * 0.5 + 0.5).toFloat()

        // Lerp between normal white tint and goal color
        val r = MathUtils.lerp(1f, goalColor.r, t)
        val g = MathUtils.lerp(1f, goalColor.g, t)
        val b = MathUtils.lerp(1f, goalColor.b,    t)
        val a = MathUtils.lerp(1f, goalColor.a,    t)
        return Color(r,g,b,a)
    }

}
