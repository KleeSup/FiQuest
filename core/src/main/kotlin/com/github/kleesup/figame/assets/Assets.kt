package com.github.kleesup.figame.assets

import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.Disposable
import ktx.assets.load

object Assets : Disposable {

    private val manager = AssetManager()

    val SOUND_ERROR = manager.load<Sound>("sound/error.mp3")
    val SOUND_CORRECT = manager.load<Sound>("sound/correct.mp3")
    val SOUND_DOOR = manager.load<Sound>("sound/door.ogg")
    val SOUND_TALKING = manager.load<Sound>("sound/talking.wav")
    val SOUND_DOOR_LOCKED = manager.load<Sound>("sound/door_locked.wav")
    val TEX_CHARACTER_IDLE = manager.load<Texture>("character/Bob_idle_anim_16x16.png")
    val TEX_CHARACTER_RUN = manager.load<Texture>("character/Bob_run_16x16.png")
    val TEX_NPC_IDLE = manager.load<Texture>("character/Amelia_idle_anim_16x16.png")
    val TEX_NPC_RUN = manager.load<Texture>("character/Amelia_run_16x16.png")
    val MUSIC_GAME = manager.load<Music>("music/Sad Town.ogg")

    fun loadAll(){
        manager.finishLoading()
    }

    override fun dispose(){
        manager.dispose()
    }

}
