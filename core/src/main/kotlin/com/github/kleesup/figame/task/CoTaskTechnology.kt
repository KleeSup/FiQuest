package com.github.kleesup.figame.task

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import com.github.kleesup.figame.ui.GuiHelper
import ktx.actors.onClick
import ktx.collections.GdxArray
import ktx.scene2d.container
import ktx.scene2d.image
import ktx.scene2d.label
import ktx.scene2d.scene2d
import ktx.scene2d.scrollPane
import ktx.scene2d.stack
import ktx.scene2d.table
import ktx.scene2d.textButton


private const val PRO = "[LIME]+[]"
private const val CON = "[RED]-[]"
private const val WARN = "[ORANGE]![]"
private const val COST = "[GOLDENROD]$[]"

private data class OptionRow(val icon: String, val text: String)
private data class TechOption(
    val letter   : String,
    val title    : String,
    val subtitle : String,
    val rows     : List<OptionRow>,
    val correct  : Boolean       // true = valid answer
)

private val OPTIONS = listOf(
    TechOption(
        letter   = "A",
        title    = "Vollständige Custom On-Premise Lösung",
        subtitle = "Maximale Kontrolle, langer Zeitplan",
        rows     = listOf(
            OptionRow(PRO,  "Maximal sicher, vollständige Datenkontrolle"),
            OptionRow(PRO,  "Keine Abhängigkeit von externen Anbietern"),
            OptionRow(CON,  "36 Monate Entwicklungszeit — viel zu lang"),
            OptionRow(CON,  "Hohe initiale Investition: ~3 Mio €"),
            OptionRow(CON,  "Großes internes Team dauerhaft gebunden")
        ),
        correct  = false
    ),
    TechOption(
        letter   = "B",
        title    = "Cloud-Lösung mit ISO 27001-Zertifizierung",
        subtitle = "Schnell verfügbar, hoher Sicherheitsstandard",
        rows     = listOf(
            OptionRow(PRO,  "Bereitstellung in ~3 Monaten"),
            OptionRow(PRO,  "Hohe Sicherheit durch zertifizierte Provider"),
            OptionRow(PRO,  "Skalierbar ohne interne Infrastruktur"),
            OptionRow(WARN, "Abhängigkeit vom Cloud-Anbieter (Vendor Lock-in)"),
            OptionRow(COST, "Setup: 200k€  •  Laufend: 50k€/Jahr")
        ),
        correct  = true
    ),
    TechOption(
        letter   = "C",
        title    = "Hybrid-Lösung (On-Premise + Cloud)",
        subtitle = "Beste Balance aus Sicherheit und Geschwindigkeit",
        rows     = listOf(
            OptionRow(PRO,  "Kritische Daten verbleiben On-Premise"),
            OptionRow(PRO,  "8–12 Monate Time-to-Market"),
            OptionRow(PRO,  "Flexibel erweiterbar"),
            OptionRow(WARN, "Komplex in Verwaltung und Betrieb"),
            OptionRow(WARN, "Erfordert Expertise in beiden Welten")
        ),
        correct  = true
    ),
    TechOption(
        letter   = "D",
        title    = "Agile Eigenentwicklung ohne Cloud",
        subtitle = "Schnelles Vorgehen, aber ohne Sicherheitsgarantien",
        rows     = listOf(
            OptionRow(PRO,  "Erster MVP in 6 Monaten möglich"),
            OptionRow(PRO,  "Vollständige Flexibilität im Code"),
            OptionRow(CON,  "Keine zertifizierte Sicherheitsinfrastruktur"),
            OptionRow(CON,  "Hohe technische Schulden durch schnelles Vorgehen"),
            OptionRow(CON,  "Skalierung komplex und teuer")
        ),
        correct  = false
    )
)

private val DOT_ACTIVE   = Color.RED//Color(0.14f, 0.52f, 0.96f, 1f)
private val DOT_INACTIVE = Color(0.35f, 0.37f, 0.45f, 1f)
private val PAGE_SLIDER = Color.RED
private val CONTEXT_BG = Color(1f,1f,1f,0.5f)


class CoTaskTechnology : Task() {

    private val pageDisplay = CurrentPageDisplay()
    private val pages = GdxArray<Table>().apply {
        OPTIONS.forEach{ add(buildPage(it)) }
    }
    private val pageSlot = scene2d.container { fill() }

    override fun buildContent(): Actor {
        return scene2d.table {
            label("Welche Technologie-Lösung passt?", "title-white")
            row()
            table {
                it.grow().pad(10f)
                background("bg-gray")
                add(pageDisplay).padTop(8f)
                row()

                // Page
                table { page ->
                    page.grow().pad(8f) // add padding around hole table to higher element
                    pad(8f) //add padding internally in-between objects
                    //left click panel
                    container { panel ->
                        panel.growY().width(32f)
                        touchable = Touchable.enabled
                        background = DrawableCache.createOrGet(PAGE_SLIDER)
                        actor = label("<", "title-white")
                        onClick {
                            pageDisplay.pageDown()
                        }
                    }

                    add(pageSlot).grow()
                    pageSlot.actor = pages[0]

                    //right click panel
                    container { panel ->
                        panel.growY().width(32f)
                        touchable = Touchable.enabled
                        background = DrawableCache.createOrGet(PAGE_SLIDER)
                        actor = label(">", "title-white")
                        onClick {
                            pageDisplay.pageUp()
                        }
                    }

                }

            }
            row()

            textButton("Diese Option wählen", "btn-subtitle"){
                it.padBottom(8f)
                pad(5f,10f,5f,10f)
                onClick {
                    if(OPTIONS[pageDisplay.currPage].correct){
                        isDisabled = true
                        color = Color.LIME
                        Assets.SOUND_CORRECT.asset.play()
                        addAction(Actions.sequence(
                            Actions.delay(2f),
                            Actions.run { finish() }))
                    }else{
                        isDisabled = true
                        color = Color.RED
                        addAction(Actions.sequence(
                            GuiHelper.shakeRightLeft(),
                            Actions.run {
                                isDisabled = false
                                color = Color.WHITE
                            }))
                        Assets.SOUND_ERROR.asset.play()
                    }
                }
            }

        }
    }

    private fun buildPage(option: TechOption) = scene2d.table {
        padLeft(8f)
        padRight(8f)
        table { header ->
            header.growX()
            pad(4f)
            align(Align.left)
            background = DrawableCache.createOrGet(Color.WHITE)
            container {
                background = DrawableCache.createOrGet(Color.RED)
                actor = label("Option ${option.letter}", "title-white").apply {
                    pad(8f)
                }
            }
            table { titles ->
                titles.padLeft(8f)
                label(option.title, "title"){ it.left() }
                row()
                label(option.subtitle, "subtitle"){ it.left() }
            }
        }

        row()

        stack { total ->
            total.grow()
            image(DrawableCache.createOrGet(CONTEXT_BG))
            scrollPane {
                setScrollingDisabled(true, false)
                setScrollbarsVisible(false)
                actor = table {
                    align(Align.topLeft)
                    option.rows.forEachIndexed { i, row ->
                        table { rowTab ->
                            rowTab.growX()
                            container { icon ->
                                icon.size(32f)
                                background = DrawableCache.createOrGet(Color.RED)
                                actor = container {
                                    size(12f)
                                    center()
                                    background = DrawableCache.createOrGet(Color.WHITE)
                                    actor = label(row.icon, "white").apply {
                                        setAlignment(Align.center)
                                    }
                                }
                            }
                            container { text ->
                                text.grow()
                                align(Align.left)
                                if(i % 2 == 0)background = DrawableCache.createOrGet(Color.GRAY.cpy().apply { a = 0.25f })
                                actor = label(row.text, "white").apply {
                                    pad(8f)
                                }
                            }
                        }
                        row()
                    }
                }
            }
        }



    }

    private inner class CurrentPageDisplay : Table(){
        var currPage = 0
            private set
        private val drawableActive = DrawableCache.createOrGet(DOT_ACTIVE)
        private val drawableInactive = DrawableCache.createOrGet(DOT_INACTIVE)
        init {
            var first = true
            OPTIONS.forEach { _ ->
                val drawable = if(first) drawableActive else drawableInactive
                first = false
                add(scene2d.image(drawable)).size(8f).pad(4f)
            }
        }

        fun pageUp(): Boolean{
            if(currPage + 1 == OPTIONS.size)return false
            setPage(currPage + 1)
            return true
        }

        fun pageDown(): Boolean{
            if(currPage == 0)return false
            setPage(currPage - 1)
            return true
        }

        fun setPage(index: Int){
            if(index == currPage)return
            (children[currPage] as Image).drawable = drawableInactive
            children.forEachIndexed { i, c ->
                if(index == i)(c as Image).drawable = drawableActive
            }
            pageSlot.actor = pages[index]
            currPage = index
        }

    }

}
