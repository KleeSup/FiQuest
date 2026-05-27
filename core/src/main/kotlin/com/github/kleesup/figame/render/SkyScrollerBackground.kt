package com.github.kleesup.figame.render

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.math.RandomXS128
import com.badlogic.gdx.utils.Array
import com.badlogic.gdx.utils.ScreenUtils
import com.github.kleesup.figame.util.Bounds
import ktx.collections.GdxArray

private const val CLOUD_SPEED = 1f
private const val CLOUD_AMOUNT = 10
object SkyScrollerBackground {

    val bounds = Bounds(0f,0f,Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())

    private val clouds = arrayOf(
        Texture("cloud/Cloud1.png"),
        Texture("cloud/Cloud2.png"),
        Texture("cloud/Cloud3.png"),
        Texture("cloud/Cloud4.png"),
        Texture("cloud/Cloud5.png"),
        Texture("cloud/Cloud6.png"),
        Texture("cloud/Cloud7.png"),)

    private val currentClouds = GdxArray<Sprite>()
    private val random = RandomXS128()

    init {
        for(i in 0 until CLOUD_AMOUNT){
            spawnCloud()
            currentClouds[i].x -= random.nextFloat(bounds.maxX * 0.5f)
        }
    }

    fun clearBackground() {
        ScreenUtils.clear(Color.SKY)
    }

    fun renderClouds(delta: Float){
        val itr = Array.ArrayIterator(currentClouds)
        var removed = 0
        while(itr.hasNext()){
            val cloud = itr.next()
            cloud.x += CLOUD_SPEED * delta
            if(cloud.x >= bounds.maxX){
                itr.remove()
                removed++
            }
        }
        repeat(removed){
            spawnCloud()
        }


    }

    private fun spawnCloud(){
        val i = random.nextInt(clouds.size)
        val y = random.nextFloat(bounds.maxY)
        val tex = clouds[i]
        val x = -tex.width.toFloat()

        currentClouds.add(Sprite(tex).apply {
            setPosition(x,y)
        })

    }

}
