package com.github.kleesup.figame.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Action
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import kotlin.repeat

object GuiHelper {

    fun shakeRightLeft(
        distance: Float = 10f,
        shakes: Int = 6,
        duration: Float = 0.4f
    ): Action {
        val singleDuration = duration / (shakes * 2)

        val sequence = Actions.sequence()

        repeat(shakes) {
            sequence.addAction( Actions.moveBy(-distance, 0f, singleDuration))
            sequence.addAction( Actions.moveBy(distance, 0f, singleDuration))
        }

        return sequence
    }

    fun fadeToColorAndBack(
        actor: Actor,
        target: Color,
        duration: Float = 0.4f
    ): Action {
        return Actions.sequence(
            Actions.run {
                // store original color on the actor
                if (actor.color != null) {
                    actor.userObject = Color(actor.color) // store copy
                }
            },
            Actions.color(target, duration / 2f),
            Actions.run {
                val original = actor.userObject as? Color
                if (original != null)actor.addAction(Actions.color(original, duration / 2f))
            }
        )
    }

}
