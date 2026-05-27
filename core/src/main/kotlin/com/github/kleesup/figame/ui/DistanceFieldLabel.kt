package com.github.kleesup.figame.ui

import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.github.kleesup.figame.FiGame
import ktx.scene2d.Scene2DSkin

//see: https://libgdx.com/wiki/graphics/2d/fonts/distance-field-fonts
class DistanceFieldLabel(text: CharSequence) : Label(text, Scene2DSkin.defaultSkin) {

    override fun draw(batch: Batch?, parentAlpha: Float) {
        batch?.shader = FiGame.instance.distanceFieldShader
        super.draw(batch, parentAlpha)
        batch?.shader = null
    }
}
