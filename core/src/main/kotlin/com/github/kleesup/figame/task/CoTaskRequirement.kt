package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.Value
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import ktx.scene2d.Scene2DSkin
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.table

private enum class Category(
    val title    : String,
    val icon     : String,
    val accent   : Color,
    val headerBg : Color
) {
    MUST      ("Must-Have",       "(!)", Color(0.10f, 0.75f, 0.28f, 1f), Color(0.05f, 0.44f, 0.16f, 1f)),
    NICE      ("Nice-to-Have",    "(~)", Color(0.95f, 0.72f, 0.08f, 1f), Color(0.52f, 0.37f, 0.03f, 1f)),
    IRRELEVANT("Nicht relevant",  "(X)", Color(0.88f, 0.18f, 0.18f, 1f), Color(0.52f, 0.08f, 0.08f, 1f))
}

private data class Req(
    val text    : String,
    val hint    : String,
    val correct : Category
)

private val ALL_REQUIREMENTS = listOf(
    Req("TLS 1.3 & Zwei-Faktor-Authentifizierung",
        "Sicherheit ist für jede Bank geschäftskritisch.",
        Category.MUST),
    Req("Ladezeit < 2 Sekunden",
        "Schlechte Performance kostet Kunden — klares Must-Have.",
        Category.MUST),
    Req("Datenschutz-Konformität",
        "Gesetzliche Pflicht, kein optionales Feature.",
        Category.MUST),
    Req("24/7-Verfügbarkeit (99,9 % Uptime)",
        "Online-Banking muss jederzeit erreichbar sein.",
        Category.MUST),
    Req("Mobile App für iOS & Android",
        "Wichtig, aber kein harter Blocker für den Launch.",
        Category.NICE),
    Req("Dunkler Modus",
        "Komfortfunktion — nützlich, aber nicht kritisch.",
        Category.NICE),
    Req("Sprachsteuerung",
        "Innovativ, aber kein Kern-Feature einer Banking-App.",
        Category.NICE),
    Req("Personalisiertes Dashboard",
        "Nettes Extra — kein geschäftskritisches Muss.",
        Category.NICE),
    Req("Integrierte Social-Media-Feeds",
        "Völlig unpassend für eine seriöse Banking-Anwendung.",
        Category.IRRELEVANT),
    Req("Lustige Darstellung von Ausgaben",
        "Spielerei — irrelevant für den Kernnutzen.",
        Category.IRRELEVANT),
    Req("Multiplayer-Gaming-Features",
        "Gehört nicht in eine Banking-Anwendung.",
        Category.IRRELEVANT),
    Req("Dating-Swipe-Interface für Überweisungen",
        "Ungeeignetes UX-Pattern für sicherheitskritische Vorgänge.",
        Category.IRRELEVANT)
)

private val BG_MAIN      = Color(0.11f, 0.12f, 0.16f, 1f)
private val CARD_BG      = Color.ROYAL.cpy().apply { a = .75f }//Color(0.18f, 0.20f, 0.27f, 1f)
private val BOX_BG       = Color.LIGHT_GRAY.cpy().apply { a = 0.75f }//Color(0.14f, 0.15f, 0.20f, 1f)
private val CORRECT_COL  = Color(0.08f, 0.78f, 0.25f, 1f)
private val WRONG_COL    = Color(0.88f, 0.12f, 0.12f, 1f)
private val HINT_BG      = Color.GOLDENROD//Color(0.10f, 0.10f, 0.15f, 0.96f)
private val COUNTER_BG   = CARD_BG//Color(0.08f, 0.09f, 0.12f, 1f)

class CoTaskRequirement : Task() {

    override fun buildContent(): Actor {

        // Working deck: shuffled, wrong cards get pushed to back
        val deck = ALL_REQUIREMENTS.shuffled().toMutableList()
        var locked = false

        // Box count labels (updated as cards are sorted)
        val boxCounts = Category.values().associateWith { 0 }.toMutableMap()

        // Current card display
        val cardBase    = DrawableCache.createOrGet(CARD_BG) as TextureRegionDrawable
        val cardTable   = Table(Scene2DSkin.defaultSkin).apply {
            background(cardBase.tint(CARD_BG))
            pad(14f, 16f, 14f, 16f)
        }
        val cardLabel   = Label("", Scene2DSkin.defaultSkin, "white").apply {
            wrap = true
            setAlignment(Align.center)
        }
        val counterLabel = Label("", Scene2DSkin.defaultSkin, "white")

        cardTable.add(cardLabel).growX().center()

        // Hint bar
        val hintBase  = DrawableCache.createOrGet(HINT_BG)
        val hintLabel = Label("", Scene2DSkin.defaultSkin, "white").apply { wrap = true }
        val hintBar   = Table(Scene2DSkin.defaultSkin).apply {
            background(hintBase.tint(HINT_BG))
            pad(8f, 12f, 8f, 12f)
            add(hintLabel).growX()
            isVisible = false
        }

        // Box count displays
        val countLabels = Category.values().associateWith {
            Label("0", Scene2DSkin.defaultSkin, "subtitle-white")
        }

        // Build box actors
        val boxes = Category.values().associateWith { cat ->
            buildBox(cat, countLabels[cat]!!)
        }

        // Flash helper
        fun flashCard(color: Color, onDone: () -> Unit) {
            cardTable.clearActions()
            cardTable.addAction(Actions.sequence(
                Actions.run  { cardTable.background = cardBase.tint(color) },
                Actions.delay(0.45f),
                Actions.run  { cardTable.background = cardBase.tint(CARD_BG) },
                Actions.run  { onDone() }
            ))
        }

        // Show next card
        fun showNext() {
            if (deck.isEmpty()) {
                Assets.SOUND_CORRECT.asset.play()
                finish()
                return
            }
            val req = deck.first()
            cardLabel.setText(req.text)
            counterLabel.setText("${ALL_REQUIREMENTS.size - deck.size + 1} / ${ALL_REQUIREMENTS.size}")
            hintBar.isVisible = false
            locked = false

            // Slide-in animation
            cardTable.clearActions()
            cardTable.color.a = 0f
            cardTable.addAction(Actions.fadeIn(0.22f))
        }

        // Tap handler on each box
        boxes.forEach { (cat, boxActor) ->
            boxActor.addListener(object : InputListener() {
                override fun touchDown(e: InputEvent, x: Float, y: Float, ptr: Int, btn: Int): Boolean {
                    if (locked || deck.isEmpty()) return false
                    locked = true

                    val req     = deck.first()
                    val correct = req.correct == cat

                    if (correct) {
                        deck.removeFirst()
                        boxCounts[cat] = (boxCounts[cat] ?: 0) + 1
                        countLabels[cat]?.setText(boxCounts[cat].toString())
                        flashCard(CORRECT_COL) { showNext() }
                    } else {
                        // Wrong — play sound, show hint, push card to back of deck
                        Assets.SOUND_ERROR.asset.play()
                        hintLabel.setText("Hinweis: ${req.hint}")
                        hintBar.isVisible = true
                        deck.removeFirst()
                        deck.add(req)  // push to back
                        flashCard(WRONG_COL) {
                            // Keep hint visible briefly then move on
                            cardTable.addAction(Actions.sequence(
                                Actions.delay(3f),
                                Actions.run { showNext() }
                            ))
                        }
                    }
                    return true
                }
            })
        }

        return scene2d.table {
            setFillParent(true)
            //background(DrawableCache.createOrGet(BG_MAIN))
            pad(8f, 10f, 8f, 10f)

            // Title row
            label("Anforderungsanalyse", "subtitle-white") {
                it.colspan(3).padBottom(6f)
            }
            row()

            // Counter row, shows progress
            add(scene2d.table {
                background(
                    DrawableCache.createOrGet(COUNTER_BG).tint(COUNTER_BG)
                )
                pad(4f, 10f, 4f, 10f)
                add(counterLabel)
            }).colspan(3).padBottom(8f)
            row()

            // Current card (centered, limited width for readability)
            add(cardTable).colspan(3).width(Value.percentWidth(0.5f, this))
                .padBottom(10f)
            row()

            // Three boxes side by side
            Category.entries.forEach { cat ->
                add(boxes[cat] as Table).grow().pad(4f)
            }
            row()

            // Hint bar spanning full width
            add(hintBar).colspan(3).growX().padTop(6f)
        }.also {
            // Trigger first card after layout
            it.addAction(Actions.sequence(
                Actions.delay(0.05f),
                Actions.run { showNext() }
            ))
        }
    }

    // Builds a tap-target box for one category
    private fun buildBox(cat: Category, countLabel: Label): Table {
        return Table(Scene2DSkin.defaultSkin).apply {
            touchable = Touchable.enabled
            background(
                DrawableCache.createOrGet(BOX_BG).tint(BOX_BG)
            )

            // Header bar with category color
            add(scene2d.table {
                background(
                    (DrawableCache.createOrGet(cat.headerBg) as TextureRegionDrawable)
                        .tint(cat.headerBg)
                )
                pad(6f, 8f, 6f, 8f)
                label("${cat.icon} ${cat.title}", "white") { it }
            }).growX()
            row()

            // Count badge in the middle of the box
            add(scene2d.table {
                pad(8f)
                add(scene2d.table {
                    background(
                        (DrawableCache.createOrGet(cat.accent) as TextureRegionDrawable)
                            .tint(cat.accent.cpy().also { it.a = 0.18f })
                    )
                    pad(6f, 16f, 6f, 16f)
                    add(countLabel)
                })
            }).grow()

            // Tap hint at bottom
            row()
            add(scene2d.table {
                pad(4f, 8f, 6f, 8f)
                label("Tippen zum Einordnen", "white") { it }
            }).growX()
        }
    }
}
