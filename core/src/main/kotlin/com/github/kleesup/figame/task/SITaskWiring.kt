package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import com.github.kleesup.figame.ui.GManager
import ktx.actors.onClick
import ktx.scene2d.Scene2DSkin
import ktx.scene2d.container
import ktx.scene2d.image
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.table

private val PORT_COLORS = listOf(
    Color(0.22f, 0.80f, 0.22f, 1f),   // 0 – green  : Switch 1
    Color(0.28f, 0.55f, 0.97f, 1f),   // 1 – blue   : Switch 2
    Color(0.97f, 0.84f, 0.08f, 1f),   // 2 – yellow : Router
    Color(0.92f, 0.20f, 0.20f, 1f)    // 3 – red    : Firewall
)

private val RACK_BG     = Color(0.13f, 0.15f, 0.18f, 1f)
private val RACK_HEADER = Color(0.09f, 0.10f, 0.13f, 1f)
private val RACK_ROW_A  = Color(0.17f, 0.19f, 0.23f, 1f)
private val RACK_ROW_B  = Color(0.15f, 0.17f, 0.21f, 1f)
private val SRC_BG      = Color(0.11f, 0.12f, 0.15f, 1f)
private val PORT_OUTER  = Color(0.30f, 0.33f, 0.38f, 1f)
private val SUBMIT_OFF  = Color(0.28f, 0.29f, 0.33f, 1f)
private val SUBMIT_ON   = Color(0.14f, 0.52f, 0.96f, 1f)
private val COL_CORRECT = Color(0.10f, 0.90f, 0.10f, 1f)

private const val WIRE_W        = 7f
private const val ROW_H         = 44f
private const val SOCKET_OUTER  = 24f
private const val SOCKET_INNER  = 14f
private const val CONN_RADIUS   = 6f   // white endpoint dot radius

data class WirePort(val id: Int, val label: String, val sub: String = "")

private val SOURCES = listOf(
    WirePort(0, "Port 1"), WirePort(1, "Port 2"),
    WirePort(2, "Port 3"), WirePort(3, "Port 4")
)
private val TARGETS = listOf(
    WirePort(0, "Switch 1", "L2-Switch"),
    WirePort(1, "Switch 2", "L2-Switch"),
    WirePort(2, "Router",   "L3-Router"),
    WirePort(3, "Firewall", "Security")
)

class SITaskWiring : Task() {

    override fun buildContent(): Actor {
        val connections     = mutableMapOf<Int, Int>()  // sourceId → targetId
        val srcActors       = mutableListOf<PortConnector>()
        val tgtActors       = mutableListOf<PortSocket>()
        val tmpVec          = Vector2()
        var draggingSrc     = -1
        var locked          = false

        // Shuffle target display order so colour is the only clue
        val shuffled = TARGETS.shuffled()

        // Wire canvas (lives above everything else in the Group)
        val canvas = WireCanvas(connections, srcActors, tgtActors)
        // CRITICAL: canvas covers the full stage: without this it swallows
        // every touch before it reaches the PortConnectors underneath.
        canvas.touchable = Touchable.disabled

        // Submit
        val submitBg    = DrawableCache.createOrGet(SUBMIT_OFF) as TextureRegionDrawable
        val submitLabel = Label("Verbindungen prüfen", Scene2DSkin.defaultSkin, "subtitle-white")
        val submitCard  = Table(Scene2DSkin.defaultSkin).apply {
            touchable = Touchable.enabled
            background(submitBg.tint(SUBMIT_OFF))
            pad(6f, 32f, 6f, 32f)
            add(submitLabel).center()
        }
        var submitReady = false

        fun refreshSubmit() {
            val ready = !locked && connections.size == SOURCES.size
            if (ready == submitReady) return
            submitReady = ready
            submitCard.background = submitBg.tint(if (ready) SUBMIT_ON else SUBMIT_OFF)
        }

        val out = WidgetGroup()

        submitCard.onClick {
            if (!submitReady || locked) return@onClick
            locked = true

            // connections where srcId != tgtId are wrong
            val wrong = connections.filter { (srcId, tgtId) -> srcId != tgtId }

            if (wrong.isEmpty()) {
                // All correct: flash green then finish
                canvas.flashCorrect()
                Assets.SOUND_CORRECT.asset.play()
                out.addAction(
                    Actions.delay(1.6f, Actions.run { finish() })
                )
            } else {
                // Drop wrong wires with gravity animation
                wrong.forEach { (srcId, tgtId) ->
                    val src = srcActors.find { it.port.id == srcId } ?: return@forEach
                    val tgt = tgtActors.find { it.port.id == tgtId } ?: return@forEach
                    canvas.dropWire(
                        src.connectionPoint(),
                        tgt.connectionPoint(),
                        PORT_COLORS[srcId]
                    )
                    connections.remove(srcId)
                }
                Assets.SOUND_ERROR.asset.play()
                locked = false
                refreshSubmit()
            }
        }

        // Left panel — cable sources
        val leftPanel = scene2d.table {
            background(DrawableCache.createOrGet(SRC_BG))
            top()

            add(scene2d.table {
                background(DrawableCache.createOrGet(RACK_HEADER))
                pad(12f, 18f, 12f, 18f)
                label("KABEL-QUELLEN", "subtitle-white") { it.center() }
            }).growX()
            row()

            SOURCES.forEach { port ->
                val connector = PortConnector(port).also { srcActors.add(it) }
                add(scene2d.table {
                    background(
                        DrawableCache.createOrGet(
                            if (port.id % 2 == 0) RACK_ROW_A else RACK_ROW_B
                        )
                    )
                    pad(0f, 18f, 0f, 4f)
                    label("Port ${port.id + 1}", "white") { it.left().padRight(8f) }
                    add().growX()
                    // Connector sits flush at the right edge — its white dot IS the wire start
                    add(connector).size(SOCKET_OUTER, SOCKET_OUTER).right()
                }).growX().height(ROW_H)
                row()
            }
        }

        // Right panel — network rack
        val rightPanel = scene2d.table {
            background(DrawableCache.createOrGet(RACK_BG))
            top()

            // Header with rack LEDs
            add(scene2d.table {
                background(DrawableCache.createOrGet(RACK_HEADER))
                pad(12f, 18f, 12f, 18f)
                label("NETZWERK-RACK", "subtitle-white") { it.left() }
                add().growX()
                // 3 red LEDs + 2 green LEDs rendered as small colored squares
                val ledRed   = Color(0.95f, 0.10f, 0.10f, 1f)
                val ledGreen = Color(0.10f, 0.90f, 0.20f, 1f)
                listOf(ledRed, ledRed, ledRed, ledGreen, ledGreen).forEachIndexed { i, c ->
                    add(scene2d.container {
                        background(
                            (DrawableCache.createOrGet(c) as TextureRegionDrawable).tint(c)
                        )
                    }).size(12f, 12f).padLeft(if (i == 3) 8f else 4f)
                }
            }).growX()
            row()

            shuffled.forEach { port ->
                val socket = PortSocket(port, connections).also { tgtActors.add(it) }
                add(scene2d.table {
                    background(
                        DrawableCache.createOrGet(
                            if (port.id % 2 == 0) RACK_ROW_A else RACK_ROW_B
                        )
                    )
                    pad(0f, 4f, 0f, 18f)
                    add(socket).size(SOCKET_OUTER, SOCKET_OUTER).left().padRight(14f)
                    label(port.label, "subtitle-white") { it.left() }
                    add().growX()
                    label(port.sub, "white") { it.right() }
                }).growX().height(ROW_H)
                row()
            }

        }

        // Drag listeners (manual, same pattern as AETaskGUI)
        srcActors.forEach { connector ->
            connector.addListener(object : InputListener() {

                override fun touchDown(
                    e: InputEvent, x: Float, y: Float, ptr: Int, btn: Int
                ): Boolean {
                    if (locked) return false
                    draggingSrc = connector.port.id
                    // Remove any existing connection from this source before starting drag
                    connections.remove(connector.port.id)
                    refreshSubmit()
                    canvas.startDrag(connector.connectionPoint(), PORT_COLORS[connector.port.id])
                    return true
                }

                override fun touchDragged(e: InputEvent, x: Float, y: Float, ptr: Int) {
                    tmpVec.set(x, y)
                    connector.localToStageCoordinates(tmpVec)
                    canvas.updateDrag(tmpVec)

                    // Highlight the socket the finger is hovering over
                    val hovered = tgtActors.firstOrNull { socket ->
                        val local = Vector2(tmpVec)
                        socket.stageToLocalCoordinates(local)
                        local.x in 0f..socket.width && local.y in 0f..socket.height
                    }
                    tgtActors.forEach { it.highlight = null }
                    if (hovered != null) hovered.highlight = PORT_COLORS[draggingSrc]
                }

                override fun touchUp(
                    e: InputEvent, x: Float, y: Float, ptr: Int, btn: Int
                ) {
                    canvas.endDrag()
                    tgtActors.forEach { it.highlight = null }

                    tmpVec.set(x, y)
                    connector.localToStageCoordinates(tmpVec)

                    val target = tgtActors.firstOrNull { socket ->
                        val local = Vector2(tmpVec)
                        socket.stageToLocalCoordinates(local)
                        local.x in 0f..socket.width && local.y in 0f..socket.height
                    }

                    if (target != null) {
                        // One target can only receive one wire
                        connections.entries.removeAll { it.value == target.port.id }
                        connections[draggingSrc] = target.port.id
                        refreshSubmit()
                    }
                    draggingSrc = -1
                }
            })
        }

        val mainTable = Table().apply {
            setFillParent(true)
            pad(20f)
            add(scene2d.container {
                background = DrawableCache.createOrGet(Color(0.75f, 0.75f, 0.75f, 0.75f))
                pad(4f)
                actor = label("Verbinde die Ports mit den richtigen Netzwerkgeräten!", "title-white")
            }).colspan(3).center().padBottom(4f)

            row()
            add(leftPanel)/*.width(258f)*/.fillY()
            add().grow()          // wire space in the middle
            add(rightPanel)/*.width(380f)*/.fillY()
            row()
            add(submitCard).colspan(3).center().padTop(4f)//.width(320f).height(48f)
        }

        out.apply {
            setFillParent(true)
            addActor(scene2d.container {
                setFillParent(true)
                image("circuit")
            })
            addActor(mainTable)
            addActor(canvas)      // canvas must be last → drawn on top of panels
        }
        return out
    }

    // A wrong connection that has been removed and is now falling
    private data class FallingWire(
        val color : Color,
        var x1: Float, var y1: Float,
        var x2: Float, var y2: Float,
        var alpha : Float = 1f,
        var vy    : Float = 0f     // vertical velocity (gravity driven)
    )

    inner class WireCanvas(
        private val connections : Map<Int, Int>,
        private val sources     : List<PortConnector>,
        private val targets     : List<PortSocket>
    ) : Actor() {
        private val tmp1 = Vector2()
        private val tmp2 = Vector2()


        private val falling    = mutableListOf<FallingWire>()
        private var dragStart  : Vector2? = null
        private var dragEnd    : Vector2? = null
        private var dragColor  : Color    = Color.WHITE
        private var flashTimer : Float    = 0f

        fun startDrag(stageStart: Vector2, color: Color) {
            dragStart = stageStart.cpy()
            dragEnd   = stageStart.cpy()
            dragColor = color
        }
        fun updateDrag(stagePos: Vector2) { dragEnd = stagePos.cpy() }
        fun endDrag() { dragStart = null; dragEnd = null }

        fun dropWire(stageStart: Vector2, stageEnd: Vector2, color: Color) {
            // Store raw stage coordinates — WireCanvas.draw() draws in stage space
            falling.add(FallingWire(color.cpy(), stageStart.x, stageStart.y, stageEnd.x, stageEnd.y))
        }

        fun flashCorrect() { flashTimer = 1.6f }

        override fun act(delta: Float) {
            super.act(delta)
            // Keep canvas covering the full stage
            stage?.let { setSize(it.width, it.height); setPosition(0f, 0f) }
            flashTimer = maxOf(0f, flashTimer - delta)

            val itr = falling.iterator()
            while (itr.hasNext()) {
                val fw = itr.next()
                fw.vy    -= 480f * delta         // gravity acceleration
                fw.y1    += fw.vy * delta
                fw.y2    += fw.vy * delta
                fw.alpha -= delta * 0.85f        // fade out over ~1.2 s
                if (fw.alpha <= 0f) itr.remove()
            }
        }

        override fun draw(batch: Batch, parentAlpha: Float) {
            val d = GManager.drawer

            // 1. Idle connector dots
            sources.forEach { src ->
                val sp = stageToLocalCoordinates(tmp1.set(src.connectionPoint()))
                d.setColor(1f, 1f, 1f, 0.85f * parentAlpha)
                d.filledCircle(sp.x, sp.y, CONN_RADIUS)
            }
            targets.forEach { tgt ->
                val ep = stageToLocalCoordinates(tmp1.set(tgt.connectionPoint()))
                val hl = tgt.highlight
                val col = when {
                    hl != null -> hl
                    connections.values.contains(tgt.port.id) -> PORT_COLORS[tgt.port.id]
                    else -> Color(0.55f, 0.57f, 0.60f, 1f)
                }
                d.setColor(col.r, col.g, col.b, parentAlpha)
                d.filledCircle(ep.x, ep.y, CONN_RADIUS + if (hl != null) 3f else 0f)
            }

            // 2. Permanent connections
            connections.forEach { (srcId, tgtId) ->
                val src = sources.find { it.port.id == srcId } ?: return@forEach
                val tgt = targets.find { it.port.id == tgtId } ?: return@forEach
                val sp  = stageToLocalCoordinates(tmp1.set(src.connectionPoint()))
                val ep  = stageToLocalCoordinates(tmp2.set(tgt.connectionPoint()))
                val col = if (flashTimer > 0f) COL_CORRECT else PORT_COLORS[srcId]
                d.setColor(col.r, col.g, col.b, parentAlpha)
                d.line(sp.x, sp.y, ep.x, ep.y, WIRE_W)
                d.filledCircle(sp.x, sp.y, CONN_RADIUS)
                d.filledCircle(ep.x, ep.y, CONN_RADIUS)
            }

            // 3. Falling wires
            falling.forEach { fw ->
                val sp = stageToLocalCoordinates(tmp1.set(fw.x1, fw.y1))
                val ep = stageToLocalCoordinates(tmp2.set(fw.x2, fw.y2))
                d.setColor(fw.color.r, fw.color.g, fw.color.b, fw.alpha * parentAlpha)
                d.line(sp.x, sp.y, ep.x, ep.y, WIRE_W)
                d.filledCircle(sp.x, sp.y, CONN_RADIUS)
                d.filledCircle(ep.x, ep.y, CONN_RADIUS)
            }

            // 4. Live drag wire
            dragStart?.let { s ->
                dragEnd?.let { e ->
                    val sp = stageToLocalCoordinates(tmp1.set(s))
                    val ep = stageToLocalCoordinates(tmp2.set(e))
                    d.setColor(dragColor.r, dragColor.g, dragColor.b, 0.82f * parentAlpha)
                    d.line(sp.x, sp.y, ep.x, ep.y, WIRE_W)
                    d.filledCircle(sp.x, sp.y, CONN_RADIUS)
                    d.filledCircle(ep.x, ep.y, CONN_RADIUS)
                }
            }
        }
    }

    // PortConnector = drag source on the left panel
    // Visual: gray square with colored inner square + white dot at right edge
    inner class PortConnector(val port: WirePort) : Table(Scene2DSkin.defaultSkin) {

        private val outerBg = DrawableCache.createOrGet(PORT_OUTER) as TextureRegionDrawable

        init {
            touchable = Touchable.enabled
            background(outerBg.tint(PORT_OUTER))
            add(Table(Scene2DSkin.defaultSkin).apply {
                background(
                    (DrawableCache.createOrGet(PORT_COLORS[port.id]) as TextureRegionDrawable)
                        .tint(PORT_COLORS[port.id])
                )
            }).size(SOCKET_INNER, SOCKET_INNER).center()
        }

        /** Right-center of this actor in stage coordinates. */
        fun connectionPoint(): Vector2 =
            localToStageCoordinates(Vector2(width, height / 2f))
    }

    // PortSocket — drop target on the right panel
    // Visual: gray square with colored inner square + indicator dot at left edge
    // Highlights when the correct-colored cable hovers over it
    inner class PortSocket(
        val port        : WirePort,
        private val connections: Map<Int, Int>
    ) : Table(Scene2DSkin.defaultSkin) {

        var highlight: Color? = null
        private val outerBg = DrawableCache.createOrGet(PORT_OUTER) as TextureRegionDrawable

        init {
            background(outerBg.tint(PORT_OUTER))
            add(Table(Scene2DSkin.defaultSkin).apply {
                background(
                    (DrawableCache.createOrGet(PORT_COLORS[port.id]) as TextureRegionDrawable)
                        .tint(PORT_COLORS[port.id])
                )
            }).size(SOCKET_INNER, SOCKET_INNER).center()
        }

        /** Left-center of this actor in stage coordinates. */
        fun connectionPoint(): Vector2 =
            localToStageCoordinates(Vector2(0f, height / 2f))
    }
}
