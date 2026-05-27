package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Dialog
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextArea
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.Value
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.github.kleesup.figame.Updateable
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.createSingleColorDrawable
import com.github.kleesup.figame.input.PlatformVerifier
import com.github.kleesup.figame.ui.GManager
import ktx.actors.onClick
import ktx.scene2d.*

class AETaskProgramming : Task() {

    // reason is either used for why it's wrong or why it's correct.
    private data class CodeTask(val code: String, val correct: Boolean, val reason: String)
    companion object{
        private val codes = listOf(
            CodeTask("""
                Funktion addiere_zahlen(a, b):
                    ergebnis = a + b
                    return ergebnis
                """.trimIndent(), true,
                "a + b ist der richtige Ausdruck für das Addieren und das Ergebnis wird zurück gegeben."),
            CodeTask("""
                Funktion ist_gerade(zahl):
                    if zahl % 2 == 1:
                        return True
                    else:
                        return False
            """.trimIndent(), false, "Bug: % 2 == 1 sollte % 2 == 0 für gerade Nummern sein, da kein Rest erwartet wird."),
            CodeTask("""
                Funktion berechne_mehrwertsteuer(preis):
                    steuer = preis * 0.19
                    return preis + steuer
            """.trimIndent(), true, "Die Berechnung preis + steuer und steuer = preis * prozentwert (hier 19%) sind korrekt") ,
            CodeTask("""
                Funktion finde_groesstes(liste):
                    groesstes = 0
                    for zahl in liste:
                        if zahl > groesstes:
                            groesstes = zahl
                    return groesstes
            """.trimIndent(), false, "Bug: Bei null anzufangen als kleinste Zahl funktioniert nicht wenn die Liste auch negative Zahlen hat. " +
                "Besser ist es beim Listenanfang (liste[0]) zu starten."),
            CodeTask("""
                Funktion passwort_groesser_oder_gleich_acht(passwort):
                    if länge(passwort) > 8:
                        return True
                    else:
                        return False
            """.trimIndent(), false, "Bug: Der Operator > vergleicht ob es größer ist, aber die Funktion soll prüfen ob es größer oder gleichgroß ist (>=).")
        )
    }
    private var codeTask = codes.random()
    private lateinit var root: Table
    private lateinit var terminal: CodeTerminal
    private lateinit var btnCorrect: TextButton
    private lateinit var btnWrong: TextButton

    override fun buildContent(): Actor {
        return scene2d.table {
            root = this@table
            val parent = this
            label("Ist der folgende Code korrekt?", "title-white"){
                it.center().top().padTop(16f).padBottom(16f)
            }
            row()
            terminal = CodeTerminal(
                codeTask.code, 2f,
                CodeTerminal.TerminalAnimation.NoTerminalAnimation(Color.LIGHT_GRAY))
            add(terminal)
                .grow()
                .center()
                .padLeft(Value.percentWidth(0.1f, parent))
                .padRight(Value.percentWidth(0.1f, parent))
                .padBottom(16f)
            row()

            table {
                btnCorrect = textButton("Richtig", "btn-subtitle"){
                    color = Color.LIME
                    pad(8f, 24f, 8f, 24f)
                    it.padRight(12f)
                    onClick { submitAnswer(true) }
                }

                btnWrong = textButton("Falsch", "btn-subtitle"){
                    color = Color.RED
                    pad(8f, 24f, 8f, 24f)
                    onClick { submitAnswer(false) }
                }
            }.padBottom(24f)

//            textButton("Bestätigen"){
//                it.center().padBottom(24f)
//                    .width(Value.percentWidth(0.4f, parent))
//                onClick {
//                    if(!isDisabled){
//                        val success = correctRegex.matches(terminal.textArea.text)
//                        Gdx.app.debug("ProgrammingTask", "Correct Answer = $success")
//                        if(success){
//                            terminal.background("green")
//                            isDisabled = true
//                            Assets.SOUND_CORRECT.asset.play()
//                            addAction(Actions.delay(1f, Actions.run { finish() }))
//                        }else{
//                            Assets.SOUND_ERROR.asset.play()
//                            shakeTerminal(terminal)
//                        }
//                    }
//                }
//            }.pad(8f, 24f, 8f, 24f)
        }
    }

    private fun submitAnswer(choseCorrect: Boolean){
        val answerCorrect = choseCorrect == codeTask.correct
        btnCorrect.isDisabled = true
        btnWrong.isDisabled = true
        if(answerCorrect){
            terminal.background("green")
            Assets.SOUND_CORRECT.asset.play()
            root.addAction(Actions.delay(1f, Actions.run { finish() }))
        }else{
            Assets.SOUND_ERROR.asset.play()
            shakeTerminal(terminal)
            val dialog = scene2d.dialog("Falsche Antwort!"){
                pad(12f).padTop(32f)
                table { tab ->
                    tab.expand().left()
                    label("Deine Antwort: ${if(codeTask.correct) "[RED]Falsch[]" else "[GREEN]Richtig[]"}", "white"){
                        it.left()
                    }
                    row()
                    label("Richtige Antwort: ${if(codeTask.correct) "[GREEN]Richtig[]" else "[RED]Falsch[]"}", "white"){
                        it.left()
                    }
                    row()
                    label(codeTask.reason, "white"){
                        it.left()
                        color = Color.YELLOW
                    }
                    row()
                    textButton("Nochmal versuchen"){
                        it.padTop(12f)
                        pad(5f,10f,5f,10f)
                        onClick {
                            this@dialog.hide()
                            btnWrong.isDisabled = false
                            btnCorrect.isDisabled = false
                            val last = codeTask
                            do {
                                codeTask = codes.random()
                            }while (last == codeTask)
                            terminal.textArea.text = codeTask.code
                        }
                    }
                }
            }
            dialog.show(GManager.stage)
        }
    }

    private fun shakeTerminal(terminal: CodeTerminal, intensity: Float = 5f,
                              duration: Float = 0.025f, shakes : Int = 3) {
        val single = duration / shakes

        val list = Actions.sequence()
        repeat(20){
            val moveX = MathUtils.random(-intensity, intensity)
            val moveY = MathUtils.random(-intensity, intensity)
            list.addAction(Actions.moveBy(moveX, moveY, single * .5f))
            list.addAction(Actions.moveBy(-moveX, -moveY, single * .5f))
        }

        terminal.addAction(
            Actions.sequence(
                Actions.run {
                    Assets.SOUND_ERROR.asset.play()
                    terminal.background("red")
                },
                list,
                Actions.run {
                    terminal.background("light-gray")
                }
            )
        )
    }

    class CodeTerminal(text: String, minRows: Float = 2f, var animation: TerminalAnimation) : Table(Scene2DSkin.defaultSkin){
        val textArea: TextArea
        init {
            animation.terminal = this
            background(createSingleColorDrawable(animation.mainColor))
            background = (background as TextureRegionDrawable).tint(animation.mainColor)
            add("T E R M I N A L").left().padTop(8f).padLeft(16f)

            row()
            textArea = TextArea(text, Scene2DSkin.defaultSkin, "code")
            textArea.setPrefRows(minRows)
            add(textArea).grow().pad(16f)

            touchable = Touchable.disabled
        }

        private fun getCursorText() = textArea.text.substring(0 until textArea.cursorPosition)
        private fun getTextAfterCursor() =textArea.text.substring(textArea.cursorPosition until textArea.text.length)

        override fun act(delta: Float) {
//            if (PlatformVerifier.instance.isMobile()) {
//                PlatformVerifier.instance.getPendingText()?.let { newText ->
//                    if (newText != getCursorText()) {          // only sync on actual change
//                        textArea.text = newText + getTextAfterCursor()
//                        textArea.cursorPosition = newText.length
//                    }
//                }
//            }
            animation.update(delta)
            super.act(delta)
        }

        abstract class TerminalAnimation(val mainColor: Color) : Updateable{

            lateinit var terminal: CodeTerminal

            class NoTerminalAnimation(mainColor: Color) : TerminalAnimation(mainColor) {
                override fun update(delta: Float) = Unit
            }

            class LerpingTerminalAnimation(mainColor: Color, private val goalColor: Color,
                                           private val duration: Float) : TerminalAnimation(mainColor){

                private var stateTime = 0f
                private var tempColor = Color(mainColor)
                override fun update(delta: Float) {
                    stateTime += delta
                    val t = (MathUtils.sin((stateTime / duration) * MathUtils.PI2) + 1f) / 2f
                    tempColor.set(mainColor).lerp(goalColor, t)
                    terminal.background = (terminal.background as SpriteDrawable).tint(tempColor)
                }

            }

        }

    }

}
