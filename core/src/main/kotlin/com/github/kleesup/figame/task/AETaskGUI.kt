package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.createSingleColorDrawable
import com.github.kleesup.figame.render.ColorPulsation
import ktx.scene2d.Scene2DSkin
import ktx.scene2d.image
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.table

private val SPK_RED          = Color(0.80f, 0.06f, 0.06f, 1f)
private val SPK_RED_DARK     = Color(0.60f, 0.04f, 0.04f, 1f)
private val SPK_WHITE        = Color(1.00f, 1.00f, 1.00f, 1f)
private val SPK_OFF_WHITE    = Color(0.96f, 0.96f, 0.97f, 1f)
private val SPK_LIGHT_GRAY   = Color(0.91f, 0.91f, 0.93f, 1f)
private val SPK_MID_GRAY     = Color(0.75f, 0.75f, 0.77f, 1f)
private val SPK_DARK         = Color(0.13f, 0.14f, 0.16f, 1f)
private val SPK_INPUT_BORDER = Color(0.82f, 0.82f, 0.84f, 1f)
private val SPK_INPUT_BG     = Color(0.99f, 0.99f, 1.00f, 1f)
private val SPK_INPUT_TEXT   = Color(0.18f, 0.18f, 0.20f, 1f)
private val SPK_SECTION_HEAD = Color(0.97f, 0.97f, 0.98f, 1f)

private val COL_USERNAME     = Color(0.22f, 0.53f, 0.94f, 1f)
private val COL_PASSWORD     = Color(0.62f, 0.18f, 0.82f, 1f)
private val COL_BALANCE      = Color(0.12f, 0.68f, 0.34f, 1f)
private val COL_TRANSACTIONS = Color(0.92f, 0.55f, 0.10f, 1f)
private val COL_PULSE        = Color(0.30f, 0.90f, 1.00f, 1f)
private val COL_SLOT_EMPTY   = Color(0.93f, 0.95f, 1.00f, 1f)
private val COL_PANEL_RIGHT  = Color(0.11f, 0.12f, 0.16f, 1f)

private const val SLOT_W   = 150f   // label slot inside a form row
private const val SLOT_H   =  36f   // matches input row height so it drops naturally
private const val INPUT_H  =  36f   // fake text-input height
private const val CHIP_W   = 200f
private const val CHIP_H   =  50f

enum class BankElem(
    val displayName : String,
    val color       : Color,
    val valueText   : String
) {
    USERNAME    ("Benutzername",      COL_USERNAME,     "bernd.mueller"),
    PASSWORD    ("Passwort",      COL_PASSWORD,     "* * * * * * * *"),
    BALANCE     ("Kontostand",       COL_BALANCE,      "Gesamt: 12.314,00 EUR"),
    TRANSACTIONS("Transaktionen", COL_TRANSACTIONS,
        "06.04.2026: Aldi Einkauf   - 4,89 EUR\n" +
                   "05.04.2026: Ebay               - 15 EUR\n" +
                   "02.04.2026: PaySafeCard  - 20 EUR\n" +
                   "23.03.2026: Robux             - 9,99 EUR")
}

class AETaskGUI : Task() {

    override fun buildContent(): Actor {
        val slots  = mutableListOf<SlotActor>()
        val chips  = mutableListOf<LabelChip>()
        val tmpVec = Vector2()

        // bounce animation

        fun bounceBack(a: Actor) {
            a.setOrigin(a.width / 2f, a.height / 2f)
            a.clearActions()
            a.addAction(Actions.sequence(
                Actions.scaleTo(1.18f, 1.18f, 0.07f),
                Actions.scaleTo(0.88f, 0.88f, 0.09f),
                Actions.scaleTo(1.06f, 1.06f, 0.05f),
                Actions.scaleTo(1.00f, 1.00f, 0.06f)
            ))
        }

        // form row: [slot label] [dark input value]
        // The slot sits where the field label normally would be.
        // The input box to the right shows the pre-filled value.

        fun formRow(elem: BankElem, isMultiLine: Boolean = false): Table {
            val slot = SlotActor(elem).also { slots.add(it) }
            val valueH = if (isMultiLine) INPUT_H * 2f else INPUT_H
            return scene2d.table {
                left()
                // Slot takes the label position (left)
                add(slot).size(SLOT_W, valueH).padRight(10f)
                // Fake input field (right) — white with light border tint
                add(scene2d.table {
                    background(createSingleColorDrawable(SPK_INPUT_BG))
                    pad(6f, 10f, 6f, 10f)
                    top().left()
                    elem.valueText.split("\n").forEachIndexed { i, line ->
                        if (i > 0) row()
                        if(elem == BankElem.BALANCE){
                            label(line, "white") {
                                color = Color.LIME
                                it.left()
                            }
                        }else{
                            label(line) { it.left() }
                        }
                    }
                }).height(valueH).growX()
            }
        }

        // section header (gray bar with red left accent)

        fun sectionHeader(text: String): Table = scene2d.table {
            background(createSingleColorDrawable(SPK_SECTION_HEAD))
            // Red left accent bar
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_RED))
            }).width(4f).fillY()
            add(scene2d.table {
                pad(8f, 14f, 8f, 14f)
                label(text, "title") { it.left() }
            }).growX()
        }

        // Sparkasse-style left panel

        // Scrollable body — login + account sections only
        val scrollBody = scene2d.table {
            background(createSingleColorDrawable(SPK_WHITE))
            top()
            // Force the table to fill the scroll pane width so growX() works
            width = 0f  // reset; ScrollPane will size it

            // Login section
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_OFF_WHITE))
                pad(20f, 24f, 20f, 24f)
                top().left()

                add(sectionHeader("Anmeldung")).growX()
                row()
                add().height(14f); row()

                add(formRow(BankElem.USERNAME)).growX()
                row()
                add().height(10f); row()

                add(formRow(BankElem.PASSWORD)).growX()
                row()
                add().height(16f); row()

                add(scene2d.table {
                    background(createSingleColorDrawable(SPK_RED))
                    pad(10f, 28f, 10f, 28f)
                    label("Anmelden", "title-white") { it.center() }
                }).growX().height(44f)
            }).growX()
            row()

            add(scene2d.table {
                background(createSingleColorDrawable(SPK_MID_GRAY))
            }).growX().height(1f)
            row()

            // Account overview section
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_WHITE))
                pad(20f, 24f, 20f, 24f)
                top().left()

                add(sectionHeader("Kontoübersicht")).growX()
                row()
                add().height(14f); row()

                add(formRow(BankElem.BALANCE)).growX()
                row()
                add().height(14f); row()

                add(formRow(BankElem.TRANSACTIONS, isMultiLine = true)).growX()
            }).growX()
        }

        // ScrollPane wrapping only the body
        val scrollPane = ScrollPane(scrollBody, ScrollPane.ScrollPaneStyle()).apply {
            setScrollingDisabled(true, false)   // vertical scroll only
            setOverscroll(false, true)           // iOS-style overscroll bounce
            setFlingTime(0.8f)                   // momentum duration
            setFlickScroll(true)                 // swipe to scroll
            setScrollBarPositions(false, false)  // hide scrollbars entirely
            setSmoothScrolling(true)
        }

        val bankPanel = scene2d.table {
            background(createSingleColorDrawable(SPK_WHITE))
            top()

            // Top nav bar
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_RED))
                pad(0f, 18f, 0f, 18f)

                add(scene2d.table {
                    background("white")
                    pad(10f, 14f, 10f, 14f)
                    image("sparkasse") { it.size(16f).center() }
                }).fillY().padRight(12f)

                label("Sparkasse", "title-white") { it.left() }
                add().growX()
                label("Online-Banking", "white") { it.right() }
            }).growX().height(52f)
            row()

            // Sub nav strip
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_RED_DARK))
                pad(6f, 18f, 6f, 18f)
                label("Mein Konto  |  Überweisung  |  Einstellungen", "white") { it.left() }
            }).growX()
            row()

            // Scrollable body
            add(scrollPane).grow()
            row()

            // Footer
            add(scene2d.table {
                background(createSingleColorDrawable(SPK_LIGHT_GRAY))
                pad(8f, 18f, 8f, 18f)
                label("Sparkasse © 2026  |  Impressum  |  Datenschutz", "default") { it.center() }
            }).growX()
        }

        // Right panel: label chips

        val rightPanel = scene2d.table {
            background(createSingleColorDrawable(COL_PANEL_RIGHT))
            pad(22f)
            top()

            label("Labels", "title-white") { it.center().padBottom(4f) }
            row()
            label("Zieh mich rein!", "white") { it.center().padBottom(24f) }
            row()

            val list = BankElem.entries.toMutableList()
            list.shuffle()
            list.forEach { elem ->
                val chip = LabelChip(elem).also { chips.add(it) }
                add(chip).size(CHIP_W, CHIP_H).padBottom(12f).center()
                row()
            }
        }

        // Manual drag wiring

        val table = Table()

        chips.forEach { chip ->
            chip.addListener(object : InputListener() {
                private var ghost: LabelChip? = null
                private var grabOffX = 0f
                private var grabOffY = 0f

                override fun touchDown(
                    event: InputEvent, x: Float, y: Float, pointer: Int, button: Int
                ): Boolean {
                    if (chip.isPlaced) return false
                    val stage = chip.stage ?: return false

                    tmpVec.set(x, y)
                    chip.localToStageCoordinates(tmpVec)
                    grabOffX = x
                    grabOffY = y

                    chip.isVisible = false
                    slots.forEach { it.startPulse() }

                    ghost = LabelChip(chip.element).also { g ->
                        g.setSize(chip.width, chip.height)
                        g.setPosition(tmpVec.x - grabOffX, tmpVec.y - grabOffY)
                        stage.addActor(g)
                    }
                    return true
                }

                override fun touchDragged(
                    event: InputEvent, x: Float, y: Float, pointer: Int
                ) {
                    tmpVec.set(x, y)
                    chip.localToStageCoordinates(tmpVec)
                    ghost?.setPosition(tmpVec.x - grabOffX, tmpVec.y - grabOffY)
                }

                override fun touchUp(
                    event: InputEvent, x: Float, y: Float, pointer: Int, button: Int
                ) {
                    ghost?.remove(); ghost = null
                    slots.forEach { it.stopPulse() }

                    tmpVec.set(x, y)
                    chip.localToStageCoordinates(tmpVec)

                    val target = slots.firstOrNull { slot ->
                        if (slot.isFilled || slot.targetElem != chip.element) return@firstOrNull false
                        val local = Vector2(tmpVec)
                        slot.stageToLocalCoordinates(local)
                        local.x in 0f..slot.width && local.y in 0f..slot.height
                    }

                    if (target != null) {
                        target.fill(chip.element)
                        chip.isPlaced = true
                        if (slots.all { it.isFilled }) {
                            Assets.SOUND_CORRECT.asset.play()
                            table.addAction(
                                Actions.delay(0.8f, Actions.run { finish() })
                            )
                        }
                    } else {
                        chip.isVisible = true
                        bounceBack(chip)
                        Assets.SOUND_ERROR.asset.play()
                    }
                }
            })
        }

        return table.apply {
            setFillParent(true)
            add(bankPanel).grow().padRight(12f)
            add(rightPanel).width(248f).fillY()
        }
    }


    class SlotActor(val targetElem: BankElem) : Table(Scene2DSkin.defaultSkin) {

        var isFilled = false
        private val pulse   = ColorPulsation(COL_PULSE, 4f)
        private var pulsing = false
        private val emptyBg: SpriteDrawable =
            (createSingleColorDrawable(COL_SLOT_EMPTY))
                .tint(COL_SLOT_EMPTY) as SpriteDrawable

        init {
            background(emptyBg)
            add(Label("? ? ?", Scene2DSkin.defaultSkin, "default"))
                .center().expand()
        }

        fun startPulse() { if (!isFilled) pulsing = true }
        fun stopPulse()  { pulsing = false; if (!isFilled) background(emptyBg) }

        fun fill(elem: BankElem) {
            isFilled = true; pulsing = false; clear()
            background(createSingleColorDrawable(elem.color.cpy().lerp(Color.WHITE, 0.18f)))
            add(Label(elem.displayName, Scene2DSkin.defaultSkin, "white"))
                .center().expand()
            setOrigin(width / 2f, height / 2f)
            addAction(Actions.sequence(
                Actions.scaleTo(1.10f, 1.10f, 0.09f),
                Actions.scaleTo(0.97f, 0.97f, 0.06f),
                Actions.scaleTo(1.00f, 1.00f, 0.06f)
            ))
        }

        override fun act(delta: Float) {
            super.act(delta)
            if (pulsing && !isFilled)
                background = emptyBg.tint(pulse.update(delta))
        }
    }


    class LabelChip(val element: BankElem) : Table(Scene2DSkin.defaultSkin) {

        var isPlaced = false

        init {
            background(
                createSingleColorDrawable(element.color)
                    .tint(element.color)
            )
            pad(8f, 16f, 8f, 16f)
            add(Label(element.displayName, Scene2DSkin.defaultSkin, "title-white"))
                .center().expand()
        }
    }
}
