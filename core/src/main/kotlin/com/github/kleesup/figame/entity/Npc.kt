package com.github.kleesup.figame.entity

import com.badlogic.gdx.math.RandomXS128
import com.github.kleesup.figame.map.GameMap
import com.github.kleesup.figame.map.GameMap.Room

class Npc(character: Character) : Human(character) {

    enum class FiNpc(val displayName: String, val location: Pair<GameMap.ObjectType, GameMap.Room>, dialog: NpcDialog){
        FIBEE("Fibee", GameMap.ObjectType.NPC_LOBBY to Room.LOBBY,
            NpcDialog.builder()
                .next("Hallo Neuling! Willkommen bei der FI!")
                .build()
        )
    }

    companion object{
        private val random = RandomXS128()
    }

    private var talking = false
    private var turnTimer = 0.0f
    private var nextTurn = 0.0f

    private var arrowState = 0.0f
    override fun act(delta: Float) {
        super.act(delta)
        arrowState += delta

        if(talking){



            return
        }
        turnTimer += delta
        if(turnTimer >= nextTurn) {
            turnTimer = 0.0f
            nextTurn = random.nextFloat(1f, 6f)
            var newFace: Face
            do {
                newFace = Face.entries.random()
            }while (newFace == face)
            face = newFace
        }
    }


    fun talk(faceTo: Face) {
        face = faceTo
        talking = true
    }

    fun exitTalk(){
        talking = false
    }

}
