package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import ktx.actors.onClick
import ktx.scene2d.Scene2DSkin
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.scrollPane

// Palette: Sparkasse/Finanz Informatik
// Primary: Sparkasse Red   #CC0000  = (0.80, 0.00, 0.00)
// Accent:  FI Navy         #003366  = (0.00, 0.20, 0.40)
// Surface: off-white       #F5F5F5  = (0.96, 0.96, 0.96)
// Card bg: light gray      #EAEAEA  = (0.92, 0.92, 0.92)
// Border:  mid gray        #CCCCCC  = (0.80, 0.80, 0.80)
// Text on cards is dark navy for readability on light backgrounds.
private val COL_CARD_DEFAULT    = Color(1.00f, 1.00f, 1.00f, 1f)  // pure white card
private val COL_CARD_SELECTED   = Color.SKY
private val COL_CARD_CORRECT    = Color(0.07f, 0.50f, 0.20f, 1f)  // Sparkasse green confirm
private val COL_CARD_WRONG      = Color(0.80f, 0.00f, 0.00f, 1f)  // Sparkasse red
private val COL_CARD_BORDER     = Color(0.80f, 0.80f, 0.82f, 1f)  // light divider
private val COL_SUBMIT_OFF      = Color(0.82f, 0.82f, 0.84f, 1f)  // gray disabled
private val COL_SUBMIT_ON       = Color.WHITE  // Sparkasse red active
private val COL_SUBMIT_TEXT_OFF = Color(0.55f, 0.55f, 0.57f, 1f)
private val COL_NUMBER_BG       = Color.MAGENTA  // FI navy badge

data class FeatureOption(
    val number  : Int,
    val title   : String,
    val body    : String,
    val correct : Boolean
)

private val OPTIONS = listOf(
    FeatureOption(
        number  = 1,
        title   = "Direkt loslegen & alles auf einmal bauen",
        body    = """
Sobald eine neue Funktion gewünscht wird, fängst du sofort an zu programmieren.
Du baust das gesamte Feature in einem Durchgang – Datenbankschema, Backend-Logik,
API-Endpunkte und das komplette Frontend auf einmal.

Wenn dir unterwegs etwas Besseres einfällt, änderst du einfach den bisherigen Code.
Tests schreibst du am Ende, falls noch Zeit bleibt. Dokumentation kann warten –
der Code erklärt sich doch von selbst.

Vorteil: Du bist anfangs sehr schnell. Nachteil: Spätere Änderungen kosten das
Zehnfache an Zeit, weil alles miteinander verknüpft ist.
        """.trimIndent(),
        correct = false
    ),
    FeatureOption(
        number  = 2,
        title   = "Schrittweise entwickeln mit klaren Anforderungen",
        body    = """
Bevor du eine Zeile Code schreibst, klärst du gemeinsam mit dem Team genau,
was das Feature leisten soll. Ihr legt Akzeptanzkriterien fest und brecht die
Aufgabe in kleine, unabhängige Teilschritte (Tickets) auf.

Jeden Teilschritt entwickelst du in einem eigenen Branch, schreibst zuerst einen
fehlschlagenden Test (TDD), implementierst dann die Logik und öffnest einen Pull
Request. Ein Kollege reviewt den Code, bevor er in den Hauptbranch gemergt wird.

So bleibt die Codebasis sauber, Fehler werden früh erkannt, und das Team behält
jederzeit den Überblick über den Fortschritt.
        """.trimIndent(),
        correct = true
    ),
    FeatureOption(
        number  = 3,
        title   = "Copy-Paste aus dem Internet & anpassen",
        body    = """
Für jede neue Funktion suchst du zunächst auf Stack Overflow oder GitHub nach
einer fertigen Lösung. Du kopierst den Code, passt Variablennamen an und fügst
ihn in dein Projekt ein – fertig.

Das spart Zeit bei einfachen Aufgaben, kann aber schnell zum Problem werden:
fremder Code folgt anderen Konventionen, enthält möglicherweise Sicherheitslücken
oder veraltete Abhängigkeiten.

Ohne zu verstehen, was der Code tut, kannst du ihn kaum warten oder debuggen.
Für Prototypen vertretbar – für produktiven Code ohne gründliche Prüfung
jedoch riskant.
        """.trimIndent(),
        correct = false
    )
)

class AETaskFeature : Task() {

    private var finished = false

    override fun buildContent(): Actor {
        var selectedIndex: Int? = null
        val cards = mutableListOf<OptionCard>()

        // Submit button — built first so cards can reference it
        // DrawableCache gives us the cached base TextureRegionDrawable; .tint() on it
        // produces a SpriteDrawable that reuses the same GPU texture — no new allocation.
        val submitBg = DrawableCache.createOrGet(COL_SUBMIT_OFF) as TextureRegionDrawable
        val submitLabel = Label("Antwort bestätigen", Scene2DSkin.defaultSkin, "title-white").apply {
            color = COL_SUBMIT_TEXT_OFF.cpy()
        }
        val submitCard = Table(Scene2DSkin.defaultSkin).apply {
            background(submitBg.tint(COL_SUBMIT_OFF))
            pad(14f, 32f, 14f, 32f)
            add(submitLabel).center()
        }
        var submitEnabled = false

        fun refreshSubmit() {
            submitEnabled = selectedIndex != null
            val bg = if (submitEnabled) COL_SUBMIT_ON else COL_SUBMIT_OFF
            submitCard.background = submitBg.tint(bg)
            submitLabel.color = if (submitEnabled) Color.WHITE else COL_SUBMIT_TEXT_OFF.cpy()
        }

        // ── option card builder ───────────────────────────────────────────

        fun buildCard(opt: FeatureOption): OptionCard {
            return OptionCard(opt).also { card ->
                cards.add(card)
                card.onClick {
                    if (card.locked) return@onClick
                    cards.forEach { it.setSelected(false) }
                    selectedIndex = cards.indexOf(card)  // index into cards, not OPTIONS
                    card.setSelected(true)
                    refreshSubmit()
                }
            }
        }

        // submit

        val table = Table()

        submitCard.onClick {
            if (!submitEnabled) return@onClick
            val idx = selectedIndex ?: return@onClick

            // Lock all cards
            cards.forEach { it.locked = true }
            submitEnabled = false
            refreshSubmit()

            val chosen  = cards[idx]
            val correct = chosen.opt.correct  // read from the card itself, index-safe

            if(finished)return@onClick
            if (correct) {
                chosen.markCorrect()
                Assets.SOUND_CORRECT.asset.play()
                table.addAction(
                    Actions.delay(1.2f, Actions.run { finish() })
                )
                finished = true
            } else {
                chosen.markWrong()
                Assets.SOUND_ERROR.asset.play()
                table.addAction(Actions.delay(0.1f, Actions.run {
                    chosen.unmark()
                    cards.forEach { it.locked = false }
                }))
            }
        }

        // layout

        val indices = mutableListOf(0,1,2)
        indices.shuffle()
        val card0 = buildCard(OPTIONS[indices[0]])
        val card1 = buildCard(OPTIONS[indices[1]])
        val card2 = buildCard(OPTIONS[indices[2]])

        return table.apply {
            setFillParent(true)
            pad(24f, 28f, 24f, 28f)
            top()

            // Title
            add(scene2d.label("Wie implementierst du ein neues Feature?", "title-white"))
                .center().colspan(3).padBottom(20f)
            row()

            // Three cards side by side — each in a scrollPane so long text scrolls
            add(wrapInScroll(card0)).grow().uniform().padRight(12f)
            add(wrapInScroll(card1)).grow().uniform().padRight(12f)
            add(wrapInScroll(card2)).grow().uniform()
            row()

            // Submit button
            add(submitCard)
                .colspan(3)
                .center()
                .padTop(20f)
                .width(360f)
                .height(52f)
        }
    }

    /** Wrap a card in a vertical-only ScrollPane so tall text is reachable. */
    private fun wrapInScroll(card: OptionCard) =
        scene2d.scrollPane() {
            actor = card
            setScrollingDisabled(true, false)
            setOverscroll(false, true)
            setFlingTime(0.5f)
            setFlickScroll(true)
            setScrollBarPositions(false, false)
            setSmoothScrolling(true)
        }

    // OptionCard

    class OptionCard(val opt: FeatureOption) : Table(Scene2DSkin.defaultSkin) {

        var locked = false
        // Single cached TextureRegionDrawable — all color variants are .tint() calls on this,
        // so only ONE GPU texture is used for the entire card background lifecycle.
        private val baseBg = DrawableCache.createOrGet(COL_CARD_DEFAULT) as TextureRegionDrawable
        private var selected = false

        init {
            background(baseBg.tint(COL_CARD_DEFAULT))
            pad(20f)
            top()

            // Number badge: navy bg, white text (always readable)
            add(Table(Scene2DSkin.defaultSkin).apply {
                background(
                    (DrawableCache.createOrGet(COL_NUMBER_BG) as TextureRegionDrawable)
                        .tint(COL_NUMBER_BG)
                )
                pad(4f, 12f, 4f, 12f)
                add(Label("Option ${opt.number}", Scene2DSkin.defaultSkin, "white"))
                    .center()
            }).left().padBottom(10f)
            row()

            // Title — dark on default/white bg; will show light against navy when selected
            add(Label(opt.title, Scene2DSkin.defaultSkin, "title").apply {
                wrap = true
            }).growX().padBottom(14f)
            row()

            // Divider
            add(Table(Scene2DSkin.defaultSkin).apply {
                background(
                    (DrawableCache.createOrGet(COL_CARD_BORDER) as TextureRegionDrawable)
                        .tint(COL_CARD_BORDER)
                )
            }).growX().height(1f).padBottom(14f)
            row()

            // Body — dark default text
            add(Label(opt.body, Scene2DSkin.defaultSkin, "default").apply {
                wrap = true
            }).growX()
        }

        fun setSelected(on: Boolean) {
            selected = on
            updateBg()
            if (on) {
                setOrigin(width / 2f, height / 2f)
                addAction(Actions.sequence(
                    Actions.scaleTo(1.03f, 1.03f, 0.07f),
                    Actions.scaleTo(1.00f, 1.00f, 0.07f)
                ))
            }
        }

        fun unmark(){
            background = baseBg.tint(COL_CARD_DEFAULT)
            selected = false
        }

        fun markCorrect() {
            background = baseBg.tint(COL_CARD_CORRECT)
            addAction(Actions.sequence(
                Actions.scaleTo(1.05f, 1.05f, 0.09f),
                Actions.scaleTo(1.00f, 1.00f, 0.09f)
            ))
        }

        fun markWrong() {
            background = baseBg.tint(COL_CARD_WRONG)
            setOrigin(width / 2f, height / 2f)
            addAction(Actions.sequence(
                Actions.moveBy( 8f, 0f, 0.05f),
                Actions.moveBy(-16f, 0f, 0.05f),
                Actions.moveBy( 16f, 0f, 0.05f),
                Actions.moveBy(-16f, 0f, 0.05f),
                Actions.moveBy( 8f, 0f, 0.05f)
            ))
        }

        private fun updateBg() {
            background = baseBg.tint(
                when {
                    selected -> COL_CARD_SELECTED
                    else     -> COL_CARD_DEFAULT
                }
            )
        }
    }
}
