package com.github.kleesup.figame.map

import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.maps.MapObject
import com.badlogic.gdx.maps.MapObjects
import com.badlogic.gdx.maps.objects.PointMapObject
import com.badlogic.gdx.maps.objects.RectangleMapObject
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.math.Rectangle
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.entity.KennyCharacterLoader
import com.github.kleesup.figame.entity.Npc
import ktx.tiled.x
import ktx.tiled.y

import kotlin.to

private const val LOBBY_SPAWN = "lobby_spawn"
private const val LOBBY_NPC = "lobby_npc"
private const val LOBBY_DOOR_AE = "door_ae"
private const val LOBBY_DOOR_SI = "door_si"
private const val LOBBY_DOOR_CO = "door_co"
private const val ROOM_SPAWN = "room_spawn"
private const val ROOM_DOOR_EXIT = "room_exit"
private const val ROOM_NPC1 = "room_npc1"
private const val ROOM_NPC2 = "room_npc2"
private const val ROOM_NPC3 = "room_npc3"
class GameMap(map : TiledMap) {

    enum class Room{
        LOBBY, AE, SI, CO
    }

    enum class ObjectType(internal val meta: String){
        NPC_LOBBY(LOBBY_NPC),
        NPC_ROOM_FIRST(ROOM_NPC1),
        NPC_ROOM_SECOND(ROOM_NPC2),
        NPC_ROOM_THIRD(ROOM_NPC3),
        DOOR_ENTER_AE(LOBBY_DOOR_AE),
        DOOR_ENTER_SI(LOBBY_DOOR_SI),
        DOOR_ENTER_CO(LOBBY_DOOR_CO),
        DOOR_ROOM_EXIT(ROOM_DOOR_EXIT),
        ;

        companion object{
            fun fromMeta(meta: String): ObjectType{
                for (objectType in entries) {
                    if(objectType.meta == meta)return objectType
                }
                throw IllegalStateException("Object type $meta not found")
            }
        }

        fun isNpc(): Boolean = name.startsWith("NPC")
        fun isDoor(): Boolean = name.startsWith("DOOR")

    }

    companion object {
        private val npcCharacter = KennyCharacterLoader.load(
            Assets.TEX_NPC_IDLE.asset,
            Assets.TEX_NPC_RUN.asset)
    }

    val objects: MapObjects = map.layers.get("meta").objects

    val lobbySpawn = objects[LOBBY_SPAWN] as PointMapObject
    val roomSpawn = objects[ROOM_SPAWN] as PointMapObject

    fun getObjectFromType(type: ObjectType): RectangleMapObject = objects[type.meta] as RectangleMapObject

    fun getTargetedObject(area: Rectangle): ObjectType?{
        for(obj in objects){
            if(obj !is RectangleMapObject)continue
            if(area.overlaps(obj.rectangle)){
                return ObjectType.fromMeta(obj.name)
            }
        }
        return null
    }

    // -=- NPCs -=-
    val npcs = mapOf(
        objects[LOBBY_NPC] to (ObjectType.NPC_LOBBY to Npc(npcCharacter)),
        objects[ROOM_NPC1] to (ObjectType.NPC_ROOM_FIRST to Npc(npcCharacter)),
        objects[ROOM_NPC2] to (ObjectType.NPC_ROOM_SECOND to Npc(npcCharacter)),
        objects[ROOM_NPC3] to (ObjectType.NPC_ROOM_THIRD to Npc(npcCharacter))).apply {
            for(entry in this){
                entry.value.second.apply {
                    setPosition(entry.key.x, entry.key.y)
                    setSize(16f,16f)
                }
            }
    }

    fun renderNPCs(batch: Batch, delta: Float){
        for(pair in npcs.values){
            pair.second.act(delta)
            pair.second.draw(batch, 1.0f)
        }
    }

}
