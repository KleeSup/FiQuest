package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Action
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.Value
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.input.PlatformVerifier
import com.github.kleesup.figame.ui.GManager
import com.github.kleesup.figame.ui.GradientSpotActor
import ktx.scene2d.scene2d
import ktx.scene2d.stack
import ktx.scene2d.table
import java.util.EnumMap

enum class TaskType{
    PROGRAMMING {
        override fun newInstance(): Task = AETaskProgramming()
    },
    GUI{
        override fun newInstance(): Task = AETaskGUI()
    },
    FEATURE{
        override fun newInstance(): Task = AETaskFeature()
    },
    WIRING{
        override fun newInstance(): Task = SITaskWiring()
    },
    HARDWARE{
        override fun newInstance(): Task = SITaskHardware()
    },
    NETWORK{
        override fun newInstance(): Task = SITaskNetwork()
    },
    REQUIREMENT{
        override fun newInstance(): Task = CoTaskRequirement()
    },
    TECHNOLOGY{
        override fun newInstance(): Task = CoTaskTechnology()
    }
    ;

    abstract fun newInstance() : Task

}

private const val size = 0.95f
private const val animationDuration = 0.3f

abstract class Task(){

    private lateinit var action: () -> Unit
    protected var stats = TaskStatistics()

    companion object{
        private var current : Task? = null

        private val totalStats = EnumMap<TaskType, TaskStatistics>(TaskType::class.java)
        fun hasAllTasksFinished() = totalStats.size == TaskType.entries.size
        fun getTotalTasksTime(): Long {
            var total = 0L
            for(stat in totalStats.values){
                total += stat.timeToComplete
            }
            return total
        }

        /**
         * Starts a task by creating the specified task interface and moving it into [current].
         * Then the animation for fading out the previous one (if there was one) and fading in the
         * newly started one begins.
         */
        fun startTask(type: TaskType, onFinish: () -> Unit = {}){
            var fadeOut: Action? = null
            if(current != null){
                if(current?.type == type)return
                fadeOut = endTask()
            }
            current = type.newInstance()
            current?.type = type
            current?.action = onFinish
            current?.build()
            GManager.stage.addActor(current?.root)
            current?.root?.setPosition(0f, -GManager.stage.height)

            val actions = Actions.sequence()
            if(fadeOut != null)actions.addAction(fadeOut)
            actions.addAction(Actions.moveTo(0f,0f, animationDuration))
            actions.addAction(Actions.run { current?.root?.layout() })
            current?.root?.addAction(actions)
        }

        /**
         * Ends a current task. This does not check if the task was completed but forces it.
         */
        fun endTask() : Action? {
            if(current == null)return null
            if(PlatformVerifier.instance.isMobile()){
                PlatformVerifier.instance.closeKeyboard()
            }

            val action = Actions.sequence(
                Actions.moveTo(0f, -GManager.stage.height, animationDuration),
                Actions.removeActor())
            current?.root?.addAction(action)

            //stats
            current!!.stats.timeToComplete = System.currentTimeMillis() - current!!.stats.timeToComplete
            totalStats[current!!.type] = current!!.stats


            current = null
            return action
        }

        /**
         * Whether there is already a displayed and running.
         */
        fun hasTaskRunning() = current != null

    }


    fun finish(){
        endTask()
        action()
    }

    private lateinit var type: TaskType
    private lateinit var root: Table

    private fun build() {
        root = scene2d.table{
            setFillParent(true)
            val parent = this
            stack{ wrap ->
                wrap.expand()
                wrap.width(Value.percentWidth(size, parent))
                wrap.height(Value.percentHeight(size, parent))
                add(GradientSpotActor(Color.RED, Color.PURPLE))
                table {
                    add(buildContent()).grow()
                }
            }
        }
    }

    abstract fun buildContent() : Actor
}

data class TaskStatistics(var timeToComplete: Long = System.currentTimeMillis())
