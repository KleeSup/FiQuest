package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Action
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.Value
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import com.github.kleesup.figame.render.ColorPulsation
import ktx.actors.alpha
import ktx.actors.onClick
import ktx.scene2d.*

private const val USER = " :> "
private const val LINE_0 = "[CYAN]Verbinde zu server.f-i.de...[]\n"
private const val LINE_1 = "[GREEN]Verbindung erfolgreich![]\n"
private const val LINE_2 = "Sende Packet an Server...\n"
private const val END = "[RED]Sitzung mit Fehlern beendet! [GRAY](Bitte wähle den Grund links)"
private enum class Error(val reason: String, val lines: String, ){
    NO_ANSWER("Keine Antwort",
        "$LINE_0$LINE_1$LINE_2[GREEN]Server hat das Packet erhalten![]\nErwarte Antwort von Server...\n[RED]Server antwortet nicht![]\n$END"),
    NO_CONNECTION("Keine Verbindung",
        "$LINE_0[RED]Die Verbindung konnte nicht hergestellt werden![]\n$END"),
    WRONG_ADDRESS("Falsche Adresse",
        "[CYAN]Verbinde zu serva_f-i;de... []\n[RED]Der Server 'serva_f-i;de' konnte nicht gefunden werden![]\nIst die Adresse richtig eingegeben?[]\n$END"),
    WRONG_ANSWER("Falsche Antwort",
        "$LINE_0$LINE_1${LINE_2}Packet erfolgreich gesendet!\nErwarte Antwort...\n[RED]Der Server hat eine ungültige Antwort gesendet![]\n$END"),
    TIMEOUT("Zeitüberschreitung",
        "${LINE_0}Die Verbindung dauert etwas länger als üblich...\n[RED]Zeitüberschreitung bei der Verbindung![]\n$END"),
    NO_NETWORK("Kein Internet",
        "$LINE_0[RED]Konnte keine Verbindung zum Server herstellen, du bist offline![]\n$END"),
}

private const val SCAN_READY = "[CYAN]Scan bereit! [GRAY](Klicke auf 'Test starten')"
private const val BEGIN_SCAN = "Starte Scan"
private const val TOTAL_SCANS = 3

class SITaskNetwork : Task() {

    private var scanCount = 0
    private val uploadPanel = UploadAnimationPanel()
    private val console = ConsolePanel()
    private val options = OptionsWindow()

    override fun buildContent(): Actor {
        return scene2d.table {
            val root = this
            setFillParent(true)
            label("Finde den Netzwerkfehler", "title-white"){
                it.colspan(2).padBottom(4f)
            }
            row()
            val halfConstraint = Value.percentWidth(0.5f, root)
            add(scene2d.stack {
                add(uploadPanel)
                add(options)
            }).width(halfConstraint).growY()
            add(console).width(halfConstraint).growY()
        }
    }

    private enum class ScanFlag {ANIMATE, STOP_ERR, RESET}
    private inner class UploadAnimationPanel() : Table(){
        private val button: TextButton
        private val line: Image = scene2d.image(DrawableCache.createOrGet(Color.GRAY))
        init {
            add(scene2d.image("cloud-server")).size(120f)
            row()
            add(line).width(4f).growY().center().pad(4f)
            row()
            add(scene2d.textButton("Test starten").apply {
                button = this
                pad(5f, 15f, 5f, 15f)
                this.onClick {
                    if(isDisabled)return@onClick
                    setScanningEnabled(false)
                    console.beginScan()
                }
            }).bottom()
        }

        fun updateScan(flag: ScanFlag){
            when(flag){
                ScanFlag.ANIMATE -> {
                    scanning = true
                    line.drawable = DrawableCache.createOrGet(Color.WHITE)
                }
                ScanFlag.STOP_ERR -> {
                    line.drawable = DrawableCache.createOrGet(Color.RED)
                    scanning = false
                }
                ScanFlag.RESET -> {
                    line.drawable = DrawableCache.createOrGet(Color.GRAY)
                    pulsation.reset()
                }
            }
        }

        private var scanning = false
        private var pulsation = ColorPulsation(Color.CYAN, 5f)
        override fun act(delta: Float) {
            super.act(delta)
            if(scanning){
                val color = pulsation.update(delta)
                if(line.drawable is TextureRegionDrawable){
                    line.drawable = (line.drawable as TextureRegionDrawable).tint(color)
                }else if(line.drawable is SpriteDrawable){
                    line.drawable = (line.drawable as SpriteDrawable).tint(color)
                }

            }
        }

        fun setScanningEnabled(scannable: Boolean){
            button.isDisabled = !scannable
            button.touchable = if(scannable) Touchable.enabled else Touchable.disabled
        }

    }

    private inner class ConsolePanel : Table(Scene2DSkin.defaultSkin){
        private val code = CodeBlock()
        lateinit var lastError: Error
        init {
            background = DrawableCache.createOrGet(Color.GRAY)
            add("T E R M I N A L").top().left().padTop(8f).padLeft(8f)
            row()
            add(scene2d.container {
                fillX()
                align(Align.top)
                pad(4f)
                background = DrawableCache.createOrGet(Color.DARK_GRAY)
                actor = code

            }).grow().top().left().pad(10f)
        }

        fun beginScan(){
            code.clear()
            val startScan = BEGIN_SCAN + " (${scanCount+1}/$TOTAL_SCANS)"
            code.setText(startScan)
            var curr = startScan
            uploadPanel.updateScan(ScanFlag.ANIMATE)
            val sequence = Actions.sequence()
            for(i in 0 until 3){
                for(j in 0 until 3){
                    sequence.addAction(Actions.run {
                        curr += "."
                        code.setText(curr)
                    })
                    sequence.addAction(Actions.delay(0.5f))
                }
                sequence.addAction(Actions.run {
                    curr = startScan
                })
            }
            //clear console
            sequence.addAction(Actions.run {
                curr = ""
                code.setText(curr)
            })
            //generate and print error
            lastError = Error.entries.random()
            for(line in lastError.lines.split('\n')){
                sequence.addAction(Actions.run {
                    curr += USER + line + '\n'
                    code.setText(curr)
                })
                sequence.addAction(Actions.delay(1f))
            }
            //fade-in left window
            sequence.addAction(Actions.delay(1f))
            sequence.addAction(Actions.run {
                uploadPanel.updateScan(ScanFlag.STOP_ERR)
                options.show()
            })
            addAction(sequence)
        }

    }

    private inner class OptionsWindow : Table(){
        init {
            //setFillParent(true)
            isVisible = false
            background = DrawableCache.createOrGet(Color.GRAY.cpy().apply { a = .85f })
            pad(10f)
            Error.entries.forEachIndexed { i, e ->
                if(i % 2 == 0)row()
                add(OptionButton(e)).expand()
            }
        }

        private val correctBg = DrawableCache.createOrGet(Color.GREEN.cpy().apply { a = .75f })
        private val incorrectBg = DrawableCache.createOrGet(Color.RED.cpy().apply { a = .75f })

        fun clickOptionAction(button: OptionButton, correct: Boolean): Action{
            return Actions.sequence().apply {
                addAction(Actions.run {
                    for(child in children){
                        if(child !== button)child.isVisible = false
                    }
                    background = if(correct) correctBg else incorrectBg
                })
                addAction(Actions.delay(2f))
                addAction(Actions.run { hide() })
                addAction(Actions.run { //Reset
                    for(child in children)child.isVisible = true
                    background = DrawableCache.createOrGet(Color.GRAY.cpy().apply { a = .85f })
                })
            }
        }

        fun show(){
            isVisible = true
            alpha = 0f
            touchable = Touchable.enabled
            addAction(Actions.fadeIn(1f))
        }

        fun hide(){
            isVisible = false
            touchable = Touchable.disabled
            addAction(Actions.fadeOut(1f))
        }

    }

    private var buttonLock = false
    private inner class OptionButton(val error: Error) : TextButton(error.reason,Scene2DSkin.defaultSkin,
        "btn-white"){
        init {
            pad(5f,10f,5f,10f)
            onClick {
                if(buttonLock)return@onClick
                buttonLock = true
                val correct = console.lastError == error
                if(correct){ // correct
                    scanCount += 1
                }else{ // wrong
                    Assets.SOUND_ERROR.asset.play()
                }
                addAction(Actions.sequence(options.clickOptionAction(this@OptionButton, correct),
                    Actions.run {
                        buttonLock = false
                        if(scanCount == TOTAL_SCANS){
                            Assets.SOUND_CORRECT.asset.play()
                            finish() //done
                        }else{
                            uploadPanel.setScanningEnabled(true) //next scan
                            uploadPanel.updateScan(ScanFlag.RESET)
                        }
                        // end of scan process
                    }))
            }
        }
    }

    private class CodeBlock : Label(SCAN_READY, Scene2DSkin.defaultSkin, "code-small"){
        init {
            touchable = Touchable.disabled
            wrap = true
        }
    }

}
