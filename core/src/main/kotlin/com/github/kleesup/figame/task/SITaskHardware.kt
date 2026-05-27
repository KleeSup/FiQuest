package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Container
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Stack
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import ktx.actors.onClick
import ktx.collections.GdxArray
import ktx.scene2d.*

private val SLOT_EMPTY = Color.GRAY.apply { a = 0.85f }
private val CORRECT_TINT = Color(0.60f, 1.00f, 0.60f, 1f)
private val TOOLTIP_BG   = Color(0.06f, 0.07f, 0.10f, 0.92f)

private enum class HwComp(
    val displayName : String,
    val slotLabel   : String,
    val spec        : String,
    val drawable     : String,
    val slotX: Float, val slotY: Float,
    val slotW: Float, val slotH: Float,
    val color       : Color
) {
    CPU("CPU",
        "CPU-Socket",     "64-Bit  3.8GHz",  "cpu",
        0.575f, 0.425f, 0.175f, 0.175f,
        Color(1.00f, 0.85f, 0.00f, 1f)),

    RAM("RAM Modul",
        "RAM-Steckplatz", "DDR5-6400  32GB", "ram",
        0.55f, 0.18f, 0.2f, 0.22f,
        Color(0.20f, 0.60f, 1.00f, 1f)),

    SSD("M.2 NVMe SSD",
        "M.2-Slot",       "2TB  Gen4x4",     "ssd",
        0.27f, 0.6f, 0.25f, 0.20f,
        Color(0.10f, 0.90f, 0.30f, 1f)),

    PSU("Netzteil 750W",
        "PSU-Schacht",    "80 PLUS Gold",    "psu",
        0.075f, 0.15f, 0.15f, 0.2f,
        Color(1.00f, 0.45f, 0.10f, 1f));

    fun getTexture() = (Scene2DSkin.defaultSkin.getDrawable(drawable) as TextureRegionDrawable).region.texture

}

class SITaskHardware : Task() {

    private val submitBtn = SubmitButton()
    private var locked = false
    private val tmpVec = Vector2()
    override fun buildContent(): Actor {
        val root = scene2d.table {
            setFillParent(true)
            add(CardPanel()).fillY()
            add(RackPanel()).grow()
        }

        val tooltipLabel = Label("", Scene2DSkin.defaultSkin, "white")
        val tooltip = Table(Scene2DSkin.defaultSkin).apply {
            background(DrawableCache.createOrGet(TOOLTIP_BG).tint(TOOLTIP_BG))
            pad(4f, 10f, 4f, 10f)
            add(tooltipLabel)
            isVisible = false
            touchable = Touchable.disabled
        }

        cards.forEach { card ->
            card.addListener(object : InputListener() {
                private var ghost: Image? = null

                override fun touchDown(e: InputEvent, x: Float, y: Float, ptr: Int, btn: Int): Boolean {
                    if (card.isPlaced || locked) return false

                    tmpVec.set(x, y)
                    card.localToStageCoordinates(tmpVec)

                    val tex    = card.comp.getTexture()
                    val aspect = tex.width.toFloat() / tex.height
                    val gh     = 64f
                    val gw     = (gh * aspect).coerceIn(24f, 120f)

                    ghost = Image(TextureRegionDrawable(tex)).also { g ->
                        g.setSize(gw, gh)
                        g.setPosition(tmpVec.x - gw / 2f, tmpVec.y - gh / 2f)
                        g.touchable = Touchable.disabled
                        g.color.a = 0.82f
                        card.stage?.addActor(g)
                    }

                    tooltipLabel.setText(card.comp.displayName)
                    tooltip.pack()
                    tooltip.setPosition(tmpVec.x - tooltip.width / 2f, tmpVec.y + gh / 2f + 8f)
                    tooltip.isVisible = true
                    card.stage?.addActor(tooltip) // re-add to ensure on top

                    slots.forEach { it.setHighlight(card.comp) }
                    return true
                }

                override fun touchDragged(e: InputEvent, x: Float, y: Float, ptr: Int) {
                    tmpVec.set(x, y)
                    card.localToStageCoordinates(tmpVec)
                    val g = ghost ?: return
                    g.setPosition(tmpVec.x - g.width / 2f, tmpVec.y - g.height / 2f)
                    tooltip.setPosition(tmpVec.x - tooltip.width / 2f, tmpVec.y + g.height / 2f + 8f)
                }

                override fun touchUp(e: InputEvent, x: Float, y: Float, ptr: Int, btn: Int) {
                    ghost?.remove(); ghost = null
                    tooltip.isVisible = false
                    slots.forEach { it.clearHighlight() }

                    tmpVec.set(x, y)
                    card.localToStageCoordinates(tmpVec)

                    // Find which slot the finger is over (allows replacing existing component)
                    val target = slots.firstOrNull { slot ->
                        val local = Vector2(tmpVec)
                        slot.stageToLocalCoordinates(local)
                        local.x in 0f..slot.width && local.y in 0f..slot.height
                    }

                    if (target != null) {
                        // If replacing, eject current occupant back to tray
                        if (target.isFilled) {
                            val prev = cards.find { it.comp == target.installedComp }
                            target.eject()
                            prev?.isPlaced = false
                            prev?.isVisible = true
                        }
                        target.install(card.comp)
                        card.isPlaced = true
                        card.isVisible = false
                        submitBtn.refreshSubmit()
                    } else {
                        card.bounceBack()
                        Assets.SOUND_ERROR.asset.play()
                    }
                }
            })
        }

        return root
    }


    private inner class CardPanel() : Table(){
        init {
            background = DrawableCache.createOrGet(Color.GRAY)
            HwComp.entries.forEach { comp ->
                //each left list item with background
                val card = ComponentCard(comp)
                cards.add(card)
                add(card).padTop(8f).padBottom(8f).padRight(8f).grow().left()
                row()
            }
        }
    }

    private val slots = GdxArray<RackSlot>()
    private inner class RackPanel() : Container<Stack>(){
        private val group = WidgetGroup()
        init {
            background = Scene2DSkin.defaultSkin.getDrawable("rack")
            actor = Stack()
            actor.setFillParent(true)
            align(Align.bottomLeft)

            // -=- Title -=-
            actor.addActor(scene2d.container {
                setFillParent(true)
                actor = label("Baue den Server zusammen!", "title-white")
                align(Align.top)
                padTop(15f)
            })

            // -=- Slots -=-
            actor.addActor(group)
            group.setFillParent(true)
            HwComp.entries.forEach {
                addSlot(RackSlot(it))
            }

            // -=- Submit button -=-
            actor.addActor(scene2d.container {
                actor = submitBtn
                setFillParent(true)
                bottom()
                padBottom(20f)
            })
        }

        fun addSlot(slot: RackSlot) {
            slots.add(slot)
            group.addActor(slot)
        }

        override fun act(delta: Float) {
            super.act(delta)
            val actualW = width
            val actualH = height
            slots.forEach { slot ->
                val sw = slot.comp.slotW * actualW
                val sh = slot.comp.slotH * actualH
                val sx = slot.comp.slotX * actualW
                // Image y=0 is TOP, LibGDX y=0 is BOTTOM so we have to flip
                val sy = actualH - (slot.comp.slotY + slot.comp.slotH) * actualH
                slot.setBounds(sx,sy, sw, sh)
            }
        }
    }

    private class RackSlot(val comp: HwComp) : Group() {
        var isFilled      = false
        var installedComp : HwComp? = null

        private val base = DrawableCache.createOrGet(Color.WHITE)

        // Empty state: dark overlay + slot label + color accent
        private val emptyTable = scene2d.table {
            touchable = Touchable.enabled
            background(base.tint(SLOT_EMPTY))
            top()
            // Color accent strip at top
            add(scene2d.table {
                background((DrawableCache.createOrGet(comp.color))
                    .tint(comp.color.cpy().also { it.a = 0.85f }))
            }).growX().height(3f).top()
            row()
            label(comp.slotLabel, "white") { it.center().expand() }
        }

        // Filled state: component image fitted to slot bounds
        private val filledImg = Image().apply { isVisible = false }

        init {
            touchable = Touchable.enabled
            addActor(emptyTable)
            addActor(filledImg)
        }

        override fun act(delta: Float) {
            super.act(delta)
            emptyTable.setBounds(0f, 0f, width, height)
            filledImg.setBounds(0f, 0f, width, height)
        }

        fun setHighlight(dragged: HwComp) {
            val alpha = /*if (dragged == comp) 0.55f else*/ 0.20f
            emptyTable.background = base.tint(dragged.color.cpy().also { it.a = alpha })
        }

        fun clearHighlight() {
            emptyTable.background = base.tint(SLOT_EMPTY)
        }

        fun install(c: HwComp) {
            isFilled      = true
            installedComp = c
            filledImg.drawable   = Scene2DSkin.defaultSkin.getDrawable(c.drawable)
            filledImg.isVisible  = true
            emptyTable.isVisible = false
            setOrigin(width / 2f, height / 2f)
            addAction(Actions.sequence(
                Actions.scaleTo(1.09f, 1.09f, 0.08f),
                Actions.scaleTo(0.97f, 0.97f, 0.06f),
                Actions.scaleTo(1.00f, 1.00f, 0.06f)
            ))
        }

        fun eject() {
            isFilled             = false
            installedComp        = null
            filledImg.isVisible  = false
            filledImg.color      = Color.WHITE
            emptyTable.isVisible = true
            emptyTable.background = base.tint(SLOT_EMPTY)
        }

        fun markCorrect() {
            filledImg.color = CORRECT_TINT
            setOrigin(width / 2f, height / 2f)
            addAction(Actions.sequence(
                Actions.scaleTo(1.06f, 1.06f, 0.08f),
                Actions.scaleTo(1.00f, 1.00f, 0.08f)
            ))
        }
    }

    private val cards = GdxArray<ComponentCard>()
    private class ComponentCard(val comp: HwComp)
        : Table(Scene2DSkin.defaultSkin) {

        var isPlaced = false
        init {
            touchable = Touchable.enabled
            background = DrawableCache.createOrGet(Color.DARK_GRAY)
            pad(6f)
            left()

            // Color accent strip on left edge
            add(scene2d.table {
                background((DrawableCache.createOrGet(comp.color)))
            }).width(4f).fillY().padRight(6f).left()

            // Thumbnail — aspect-correct
            val drawable = Scene2DSkin.defaultSkin.getDrawable(comp.drawable)
            val tex = (drawable as TextureRegionDrawable).region.texture
            val aspect = tex.width.toFloat() / tex.height
            val thumbH = 42f
            val thumbW = (thumbH * aspect).coerceIn(16f, 72f)
            add(Image(drawable)).size(thumbW, thumbH)
                .left().padRight(7f)

            // Labels
            add(scene2d.table {
                top().left()
                label(comp.displayName, "white") { it.left() }
                row()
                label(comp.spec, "white") { it.left() }
            }).left().expandY()
        }

        fun bounceBack() {
            setOrigin(width / 2f, height / 2f)
            clearActions()
            addAction(Actions.sequence(
                Actions.scaleTo(1.10f, 1.10f, 0.07f),
                Actions.scaleTo(0.91f, 0.91f, 0.08f),
                Actions.scaleTo(1.03f, 1.03f, 0.05f),
                Actions.scaleTo(1.00f, 1.00f, 0.05f)
            ))
        }
    }

    private inner class SubmitButton : TextButton("Bestätigen", Scene2DSkin.defaultSkin, "btn-subtitle-white"){
        init {
            touchable = Touchable.enabled
            isDisabled = false
            pad(5f, 15f, 5f, 15f)
            onClick {
                println("hi")
                if(isDisabled)return@onClick
                locked = true
                if (slots.all { it.installedComp == it.comp }) {
                    slots.forEach { it.markCorrect() }
                    Assets.SOUND_CORRECT.asset.play()
                    this@SubmitButton.addAction(
                        Actions.delay(1.5f, Actions.run { finish() })
                    )
                } else {
                    slots.filter { it.installedComp != it.comp }.forEach { slot ->
                        val prev = cards.find { it.comp == slot.installedComp }
                        slot.eject()
                        prev?.isPlaced = false
                        prev?.isVisible = true
                    }
                    Assets.SOUND_ERROR.asset.play()
                    locked = false
                    refreshSubmit()
                }
            }
        }

        fun refreshSubmit(){
            isDisabled = !(!locked && slots.all { it.isFilled })
        }

    }

}
