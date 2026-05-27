package com.github.kleesup.figame.entity

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.TextureRegion
import ktx.collections.GdxArray

object KennyCharacterLoader {

    private const val frameWidth = 16
    private const val frameHeight = 32
    private const val framesPerFace = 6
    private const val idleDuration = 1f / 8f
    private const val walkDuration = 1f / 5f
    private val faceSet = arrayOf(Face.RIGHT, Face.BACK, Face.LEFT, Face.FRONT)

    fun load(idleFrames: Texture, walkFrames: Texture) : Character{
        return Character(loadSet(idleFrames, idleDuration), loadSet(walkFrames, walkDuration))
    }

    private fun splitFromLeftBottom(frames: Texture) : GdxArray<GdxArray<TextureRegion>>{
        val region = TextureRegion(frames)
        var x: Int = region.regionX
        val y: Int = region.regionY
        val width: Int = region.regionWidth
        val height: Int = region.regionHeight

        val rows: Int = height / frameHeight
        val cols: Int = width / frameWidth

        val startX = x
        val tiles = GdxArray<GdxArray<TextureRegion>>()
        repeat(rows){
            tiles.add(GdxArray<TextureRegion>().apply {
                repeat(cols){
                    add(TextureRegion(frames))
                }
            })
        }

        // start from bottom row and move upward
        for (row in 0..<rows) {
            val currentY: Int = y + (rows - 1 - row) * frameHeight

            x = startX
            var col = 0
            while (col < cols) {
                tiles[row]!![col] = TextureRegion(frames, x, currentY, frameWidth, frameHeight)
                col++
                x += frameWidth
            }
        }

        return tiles
    }

    private fun loadSet(frames: Texture, duration: Float) : AnimationSet{
        val split = splitFromLeftBottom(frames)
        val out = AnimationSet(Face.entries.size)
        repeat(Face.entries.size) { out.add(Animation(0f)) } //init empty
        faceSet.forEachIndexed { i, face ->
            val offset = i * framesPerFace
            val frames = GdxArray<TextureRegion>(framesPerFace)
            for (frame in 0 until framesPerFace){
                val tex = split[0][frame + offset]
                frames.add(tex)
            }
            out.set(face.ordinal, Animation<TextureRegion>(
                duration, frames, Animation.PlayMode.LOOP))
        }
        return out
    }

}


