package com.github.kleesup.figame.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.Disposable
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.github.kleesup.figame.assets.createSingleColorDrawable
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.table
import space.earlygrey.shapedrawer.ShapeDrawer

/**
 * Graphics manager. Resolution is 1280 × 720 (16:9)
 */
const val RESOLUTION_W = 1280f
const val RESOLUTION_H = 720f
object GManager : Disposable {

    val stage: Stage = Stage(ScreenViewport()).apply { Gdx.input.inputProcessor = this }
    private val portrait_stage: Stage = Stage(ScreenViewport())
    private var isPortrait: Boolean = false

    init {
        buildPortraitDisplay()
    }

    val drawer: ShapeDrawer = stage.run {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.drawPixel(0,0)
        ShapeDrawer(this.batch, TextureRegion(Texture(pixmap)))
    }

    fun updateAndDraw(){
        if(isPortrait){
            ScreenUtils.clear(Color.BLACK)
            portrait_stage.viewport.apply()
            portrait_stage.draw()
        }else{
            stage.act()
            stage.draw()
        }
    }

    fun update(width: Int, height: Int){
        isPortrait = width < height
        if(isPortrait)portrait_stage.viewport.update(width, height, true)
        else stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        portrait_stage.dispose()
        drawer.region.texture.dispose()
    }

    private fun buildPortraitDisplay(){
        portrait_stage.addActor(scene2d.table {
            setFillParent(true)
            label("Bitte", "title-white")
            row()
            label("drehe", "title-white")
            row()
            label("den", "title-white")
            row()
            label("Bildschirm!", "title-white")
        })
    }

}

