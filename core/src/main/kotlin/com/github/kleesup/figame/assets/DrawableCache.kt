package com.github.kleesup.figame.assets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Array
import com.badlogic.gdx.utils.Disposable
import ktx.collections.GdxMap
import ktx.collections.getOrPut

object DrawableCache : Disposable {
    private val cache = GdxMap<Color, TextureRegionDrawable>()

    fun createOrGet(color: Color): TextureRegionDrawable{
        return cache.getOrPut(color) {
            createSingleColorDrawable(color)
        }
    }

    override fun dispose() {
        val itr = cache.values().iterator()
        while(itr.hasNext){
            val d = itr.next()
            if(d is TextureRegionDrawable)d.region.texture.dispose()
            itr.remove()
        }
    }

}
