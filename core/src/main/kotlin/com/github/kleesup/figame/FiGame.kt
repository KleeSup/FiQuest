package com.github.kleesup.figame

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.maps.tiled.TiledMapLoader
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.utils.Logger
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import com.github.kleesup.figame.assets.buildSkin
import com.github.kleesup.figame.entity.Human
import com.github.kleesup.figame.entity.KennyCharacterLoader
import com.github.kleesup.figame.input.PlatformVerifier
import com.github.kleesup.figame.screen.GameScreen
import com.github.kleesup.figame.task.Task
import com.github.kleesup.figame.task.TaskType
import com.github.kleesup.figame.ui.GManager
import ktx.assets.toInternalFile
import ktx.collections.GdxArray
import ktx.scene2d.Scene2DSkin
import space.earlygrey.shapedrawer.ShapeDrawer

const val REFERENCE_WIDTH = 960
const val REFERENCE_HEIGHT = 720

class FiGame : ApplicationAdapter(){

    companion object{
        lateinit var instance: FiGame
    }

    lateinit var distanceFieldShader: ShaderProgram
    lateinit var outlineShader: ShaderProgram

    var currentScreen : Screen? = null
        set(value) {
            field?.hide()
            field?.dispose()
            field = value
            field?.show()
        }

    override fun create() {
        instance = this
        Gdx.app.logLevel = Logger.DEBUG
        Assets.loadAll()
        //build skin
        buildSkin()
        //init distance field
        distanceFieldShader = ShaderProgram("shader/distance-field.vert".toInternalFile(),
            "shader/distance-field.frag".toInternalFile())
        if(!distanceFieldShader.isCompiled){ //TODO maybe don't stop app, make shaders optional?
            Gdx.app.error("Startup", "Couldn't compile distance field shader!")
        }

        outlineShader = ShaderProgram("shader/outline.vert".toInternalFile(), "shader/outline.frag".toInternalFile())
        if(!outlineShader.isCompiled){ //TODO maybe don't stop app, make shaders optional?
            Gdx.app.error("Startup", "Couldn't compile outline shader!")
        }

        currentScreen = GameScreen(TiledMapLoader().load("map/office.tmx"))
        Assets.MUSIC_GAME.asset.isLooping = true
        Assets.MUSIC_GAME.asset.volume = 0.1f
        Assets.MUSIC_GAME.asset.play()
    }

    override fun resize(width: Int, height: Int) {
        GManager.update(width, height)
        currentScreen?.resize(width, height)
    }

    override fun render() {
        currentScreen?.render(Gdx.graphics.deltaTime)
        GManager.updateAndDraw()
    }

    override fun dispose() {
        currentScreen?.dispose()
        GManager.dispose()
        Assets.dispose()
        DrawableCache.dispose()
    }
    override fun pause() {
        currentScreen?.pause()
        Assets.MUSIC_GAME.asset.pause()
    }

    override fun resume() {
        currentScreen?.resume()
        Assets.MUSIC_GAME.asset.play()
    }
}
