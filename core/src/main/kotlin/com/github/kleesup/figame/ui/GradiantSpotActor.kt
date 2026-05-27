package com.github.kleesup.figame.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Disposable

class GradientSpotActor(
    mainColor: Color,
    spotColor: Color
) : Image(), Disposable {

    private val shader: ShaderProgram

    private val main = Color(mainColor)
    private val spot = Color(spotColor)

    private var time = 0f
    var falloff = 1.2f

    init {
        // Required for custom shaders
        ShaderProgram.pedantic = false

        shader = ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        require(shader.isCompiled) {
            "Shader compile error:\n${shader.log}"
        }

        // 1x1 white texture
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        drawable = TextureRegionDrawable(Texture(pixmap))
        pixmap.dispose()
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        batch.shader = shader

        shader.setUniformf("u_mainColor", main)
        shader.setUniformf("u_spotColor", spot)
        shader.setUniformf("u_falloff", falloff)

        // Animate spot in a circle
        val x = 0.5f + MathUtils.cos(time) * 0.35f
        val y = 0.5f + MathUtils.sin(time) * 0.35f
        shader.setUniformf("u_spotPos", x, y)

        super.draw(batch, parentAlpha)

        batch.shader = null
    }

    override fun act(delta: Float) {
        super.act(delta)
        time += delta
    }

    fun setColors(mainColor: Color, spotColor: Color) {
        main.set(mainColor)
        spot.set(spotColor)
    }

    override fun dispose() {
        shader.dispose()
        (drawable as TextureRegionDrawable).region.texture.dispose()
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 a_position;
            attribute vec4 a_color;
            attribute vec2 a_texCoord0;

            uniform mat4 u_projTrans;

            varying vec2 v_texCoords;

            void main() {
                v_texCoords = a_texCoord0;
                gl_Position = u_projTrans * a_position;
            }
        """

        private const val FRAGMENT_SHADER = """
            #ifdef GL_ES
            precision mediump float;
            #endif

            uniform vec4 u_mainColor;
            uniform vec4 u_spotColor;
            uniform vec2 u_spotPos;
            uniform float u_falloff;

            varying vec2 v_texCoords;

            void main() {
                float dist = distance(v_texCoords, u_spotPos);
                float t = clamp(pow(dist, u_falloff), 0.0, 1.0);
                gl_FragColor = mix(u_spotColor, u_mainColor, t);
            }
        """
    }
}
