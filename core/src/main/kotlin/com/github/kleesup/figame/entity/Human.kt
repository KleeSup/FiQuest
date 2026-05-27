package com.github.kleesup.figame.entity

import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import kotlin.math.abs

open class Human(protected val character: Character) : Image() {

    var face: Face = Face.FRONT
        protected set
    protected var stateTime : Float = 0f
    protected var isWalking : Boolean = false
    protected var img : TextureRegionDrawable =
        TextureRegionDrawable(character.getIdleAnimation(face).getKeyFrame(0f))
    init {
        drawable = img
    }

    var frameMovement = Vector2(0f, 0f)


    override fun act(delta: Float) {
        super.act(delta)
        isWalking = !frameMovement.isZero
        stateTime += delta
        if(isWalking){
            val ax = abs(frameMovement.x)
            val ay = abs(frameMovement.y)
            val margin = 0.1f

            face = if (ax > ay + margin) {
                // Clearly moving horizontally
                if (frameMovement.x > 0f) Face.RIGHT else Face.LEFT
            } else if (ay > ax + margin) {
                // Clearly moving vertically
                if (frameMovement.y > 0f) Face.BACK else Face.FRONT
            } else {
                // Diagonal -> horizontal wins
                if (frameMovement.x > 0f) Face.RIGHT else Face.LEFT
            }
        }
    }

    override fun draw(batch: Batch?, parentAlpha: Float) {
        batch as Batch
        if(isWalking){
            img.region = character.getWalkAnimation(face).getKeyFrame(stateTime)
        }else{
            img.region = character.getIdleAnimation(face).getKeyFrame(stateTime)
        }
        super.draw(batch,parentAlpha)
    }
}
