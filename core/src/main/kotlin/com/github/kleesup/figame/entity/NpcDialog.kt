package com.github.kleesup.figame.entity

import ktx.collections.GdxArray
import java.util.ArrayList

class NpcDialog(private val steps: Array<Step>) {

    companion object{
        fun builder() = Builder()
    }

    private var currentLevel = 0

    fun interact(){
        val current = getCurrent()
        if(current.action != null)current.action()
        else tryAdvance()
    }

    /**
     * Tries to advance the dialog by one step. Fails if i.e. the dialog has reached its end or the set condition
     * for the current step was not reached.
     * @return Whether the advancing was successful.
     */
    fun tryAdvance(): Boolean{
        if(hasEnded())return false
        val current = getCurrent()
        if(current.condition != null && !current.condition())return false
        currentLevel++
        return true
    }


    fun hasEnded() = currentLevel >= steps.size - 1

    fun getCurrent(): Step{
        return steps[currentLevel]
    }

    fun getCurrentProgress() = currentLevel

    data class Step(val text: String, val action: (() -> Unit)? = null, val condition: (() -> Boolean)? = null)

    class Builder(){
        private val steps = ArrayList<Step>()

        fun next(text: String, action: (() -> Unit)? = null, condition: (() -> Boolean)? = null): Builder{
            steps.add(Step(text, action, condition))
            return this
        }

        fun build(): NpcDialog{
            return NpcDialog(steps.toTypedArray())
        }

    }

}
