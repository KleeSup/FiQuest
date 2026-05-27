package com.github.kleesup.figame.entity

import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.TextureRegion
import ktx.collections.GdxArray

typealias AnimationSet = GdxArray<Animation<TextureRegion>>

data class Character(val idle : AnimationSet, val walk : AnimationSet){

    fun getIdleAnimation(face: Face) : Animation<TextureRegion> = idle.get(face.ordinal)
    fun getWalkAnimation(face: Face) : Animation<TextureRegion> = walk.get(face.ordinal)

}
