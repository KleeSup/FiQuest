package com.github.kleesup.figame.entity

import com.badlogic.gdx.math.Vector2
import kotlin.math.abs
import kotlin.math.ceil

enum class Face(val dir: Vector2) {
    FRONT(Vector2(0f,-1f)),
    BACK(Vector2(0f,1f)),
    LEFT(Vector2(-1f,0f)),
    RIGHT(Vector2(1f,0f))
    ;

    companion object {
        /**
         * Gets the facing direction from one tile to another.
         *
         * @param from starting tile position
         * @param to target tile position
         * @return Face relative from `from` toward `to`
         */
        fun fromTo(from: Vector2, to: Vector2): Face {
            val dx = to.x - from.x
            val dy = to.y - from.y

            return if (abs(dx) > abs(dy)) {
                if (dx > 0f) RIGHT else LEFT
            } else {
                if (dy > 0f) BACK else FRONT
            }
        }
    }

}
