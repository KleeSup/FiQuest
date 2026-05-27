package com.github.kleesup.figame.screen

import com.badlogic.gdx.Screen
import com.github.kleesup.figame.FiGame

abstract class BaseScreen : Screen {

    protected val main : FiGame
        get() = FiGame.instance

    protected var paused = false
    override fun pause() {
        paused = true
    }
    override fun resume() {
        paused = false
    }

    override fun resize(width: Int, height: Int) {}
    override fun hide() {}
    override fun dispose() {}
}
