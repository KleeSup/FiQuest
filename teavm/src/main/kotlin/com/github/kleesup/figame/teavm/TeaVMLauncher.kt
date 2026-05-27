@file:JvmName("TeaVMLauncher")

package com.github.kleesup.figame.teavm

import com.badlogic.gdx.Gdx
import com.github.xpenatan.gdx.backends.teavm.TeaApplicationConfiguration
import com.github.xpenatan.gdx.backends.teavm.TeaApplication
import com.github.kleesup.figame.FiGame
import com.github.kleesup.figame.input.PlatformVerifier
import com.github.kleesup.figame.ui.RESOLUTION_H
import com.github.kleesup.figame.ui.RESOLUTION_W
import com.github.xpenatan.gdx.backends.teavm.TeaAssetPreloadListener

/** Launches the TeaVM/HTML application. */
fun main() {
    val config = TeaApplicationConfiguration("canvas").apply {
        //// If width and height are each greater than 0, then the app will use a fixed size.
        //width = 640
        //height = 480
        //// If width and height are both 0, then the app will use all available space.
        width = 0
        height = 0
    }
    PlatformVerifier.instance = HtmlPlatformVerifier()
    TeaApplication(FiGame(), config)
}
