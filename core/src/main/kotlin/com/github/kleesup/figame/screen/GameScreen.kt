package com.github.kleesup.figame.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Input.Keys
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.maps.MapLayer
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer
import com.badlogic.gdx.math.RandomXS128
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Container
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad
import com.badlogic.gdx.scenes.scene2d.ui.Value
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.github.kleesup.figame.assets.Assets
import com.github.kleesup.figame.assets.DrawableCache
import com.github.kleesup.figame.entity.Face
import com.github.kleesup.figame.entity.Human
import com.github.kleesup.figame.entity.KennyCharacterLoader
import com.github.kleesup.figame.entity.Npc
import com.github.kleesup.figame.entity.NpcDialog
import com.github.kleesup.figame.map.GameMap
import com.github.kleesup.figame.map.GameMap.Room
import com.github.kleesup.figame.render.SkyScrollerBackground
import com.github.kleesup.figame.render.TileMapRenderer
import com.github.kleesup.figame.task.Task
import com.github.kleesup.figame.task.TaskType
import com.github.kleesup.figame.ui.GManager
import ktx.actors.alpha
import ktx.actors.onClick
import ktx.actors.setPosition
import ktx.collections.GdxArray
import ktx.collections.lastIndex
import ktx.scene2d.*
import ktx.tiled.width
import ktx.tiled.x
import ktx.tiled.y
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt

private const val WORLD_UNIT = 16f
private const val INV_WORLD_UNIT = 1f / WORLD_UNIT
private const val PLAYER_SPEED = 35f
class GameScreen(map: TiledMap) : BaseScreen() {

    private val metaMap = GameMap(map)
    private val viewport = ExtendViewport(10 * WORLD_UNIT, 5 * WORLD_UNIT)
    private val mapRenderer = TileMapRenderer(map)
    private val human = Human(KennyCharacterLoader.load(
        Assets.TEX_CHARACTER_IDLE.asset,
        Assets.TEX_CHARACTER_RUN.asset)).apply {
        setSize(16f, 16f)
    }
    private val npcCharacter = KennyCharacterLoader.load(
        Assets.TEX_NPC_IDLE.asset,
        Assets.TEX_NPC_RUN.asset)

    // -=- UI -=-

    private lateinit var actor: Actor
    private val interactButton = InteractButton()
    private val header = Header()
    private lateinit var joystick: Touchpad
    override fun show() {
        teleportToLobby()

        actor = WidgetGroup().apply {
            setFillParent(true)

            addActor(scene2d.table {
                setFillParent(true)
                add(header).expand().colspan(2).align(Align.top).width(Value.percentWidth(0.5f, this)).padTop(10f)
                row()
                joystick = touchpad(.5f){
                    it.expand()
                    it.left()
                    it.bottom()
                    it.padLeft(50f)
                    it.padBottom(50f)
                    alpha = 0.5f
                }
                container {
                    it.expand().bottom().right().padRight(50f).padBottom(50f)
                    actor = interactButton
                    touchable = Touchable.enabled
                }
            })
        }
        GManager.stage.addActor(actor)
    }

    private inner class InteractButton : Table() {


        init {
            add(scene2d.image("pointer"))
            row()
            add(scene2d.label("KLICK!", "title-white"))
            onClick {
                if(currentTarget == null)return@onClick
                interact()
            }
        }

        override fun draw(batch: Batch?, parentAlpha: Float) {
            parent.alpha = if (currentTarget != null) 1f else 0.5f
            val color = if(currentTarget != null) Color.YELLOW else Color.WHITE
            this.color.set(color)
            for (actor in children) {
                actor.color.set(color)
            }
            super.draw(batch, parentAlpha)
        }
    }

    private class Header : Container<Label>(Label("???", Scene2DSkin.defaultSkin, "title-white")) {

        companion object{
            private const val FADE_DURATION = 0.25f
        }

        init {
            background = DrawableCache.createOrGet(Color.PURPLE)
            padTop(10f).padBottom(10f)
            alpha = 0f
        }

        fun show(text: String){
            addAction(Actions.sequence(
                Actions.run {
                    alpha = 0f
                    actor.setText(text)
                },
                Actions.fadeIn(FADE_DURATION)
            ))
        }

        fun hide(){
            addAction(Actions.sequence(Actions.run {
                alpha = 1f
            },
                Actions.fadeOut(FADE_DURATION)
            ))
        }

    }

    private object SelectArrow : Image(){
        private val tex = Texture("animation/green_arrow.png")
        private val frames = TextureRegion.split(tex, 300, 300)
        private val animation = run {
            val total = GdxArray<TextureRegion>()
            for(i in 0 until frames.size){
                for(frame in frames[i]){
                    total.add(frame)
                }
            }
            total.removeIndex(total.lastIndex) // There is one empty frame in the tile sheet which has to be removed.
            val out = Animation(0.015f, total)
            out.playMode = Animation.PlayMode.LOOP
            out
        }
        init {
            drawable = TextureRegionDrawable(frames[0][0])
            setSize(8f,8f)
        }
        var stateTime = 0.0f

        override fun act(delta: Float) {
            super.act(delta)
            stateTime += delta
            (drawable as TextureRegionDrawable).region = animation.getKeyFrame(stateTime)
        }
    }


    private inner class NpcDialogActor : Table(){

        private var currIndex = 0
        private var goalText = ""
        private val label: Label
        private val btn: TextButton
        init {
            setFillParent(true)
            val first = FiNpc.getFor(currentTarget!! to currentRoom)!!
            add(scene2d.table {
                pad(25f)
                setBackground("dialog-bg") //DrawableCache.createOrGet(Color(1f, 1f, 238 / 255f, 1f))
                table{
                    label(first.name, "title-white"){
                        it.bottom()
                        color = Color.RED
                    }
                    row()
                    image(npcCharacter.idle.get(Face.FRONT.ordinal).getKeyFrame(0f)){
                        it.grow().top().size(128f)
                    }
                }
                label = label("", "subtitle"){
                    it.grow().padLeft(20f)
                    wrap = true
                }
                row()
                btn = textButton("Weiter", "dialog"){
                    it.colspan(2).pad(10f)
                    pad(5f,10f,5f,10f)
                    isDisabled = true
                    onClick {
                        if(isDisabled)return@onClick
                        if(first.dialog.hasEnded()){
                            hide()
                            return@onClick
                        }
                        val last = first.dialog.getCurrent()
                        first.dialog.interact()
                        val current = first.dialog.getCurrent()
                        if(last != current){
                            setNextPage(current.text)
                        }
                    }

                }
            }).width(Value.percentWidth(0.5f, this))

            setNextPage(first.dialog.getCurrent().text)
            interactButton.touchable = Touchable.disabled
            joystick.touchable = Touchable.disabled
        }

        private fun setNextPage(text: String){
            currIndex = 0
            goalText = text
            label.setText("")
            Assets.SOUND_TALKING.asset.play(0.25f)
        }

        private val DURATION = 0.03f
        private var state = 0.0f

        override fun act(delta: Float) {
            super.act(delta)
            state += delta
            if(state < DURATION)return
            state = 0f
            if(goalText != label.text.toString()){
                label.setText(label.text.toString() + goalText[currIndex])
                currIndex++
                if(currIndex == goalText.length){ //done
                    btn.isDisabled = false
                    Assets.SOUND_TALKING.asset.stop()
                }
            }
        }

        override fun remove(): Boolean {
            Assets.SOUND_TALKING.asset.stop()
            return super.remove()
        }

        fun hide(){
            remove()
            currentTalking!!.exitTalk()
            currentTalking = null
            interactButton.touchable = Touchable.enabled
            joystick.touchable = Touchable.enabled
        }

    }

    inner class EndCard(total: Long = Task.getTotalTasksTime()) : Table(Scene2DSkin.defaultSkin){
        init{
            val totalSeconds = total / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            var out = ""
            if(hours > 0)out += "$hours Stunden "
            if(minutes > 0)out += "$minutes Minuten "
            out += "$seconds Sekunden"

            setFillParent(true)
            add(scene2d.table {
                setBackground("dialog-bg")
                padTop(50f).padBottom(50f)
                label("Herzlichen Glückwunsch!", "title-white"){
                    it.expand()
                    color = Color.LIME
                }
                row()
                label("Du hast alle ${TaskType.entries.size} Aufgaben erledigt!", "subtitle")
                row()
                table{
                    it.expand()
                    label("Gebrauchte Gesamtzeit: ", "subtitle")
                    label(out, "subtitle-white"){
                        color = Color.PURPLE
                    }
                }
                row()

                label("Hat dir das Spiel gefallen? Dann finde mehr über uns heraus unter www.f-i.de!",
                    "subtitle-white"){
                    color = Color(0f,1f,0f,0.5f)
                }

                row()
                image("logo"){
                    it.expand().bottom().width(400f).height(100f)
                }
            }).grow().pad(100f, 150f, 100f, 150f)
            addAction(Actions.sequence(
                Actions.run {
                    GManager.stage.root.removeActor(actor)
                    setPosition(0f, -(GManager.stage.height))
                },
                Actions.moveTo(0f, 0f, 0.25f)
            ))
        }
    }

    // -=- NPCs -=-
    private data class FiNpc(val name: String, val location: Pair<GameMap.ObjectType, Room>, val dialog: NpcDialog,
                             var taskDone: Boolean = false){
        companion object{
            private val register = HashMap<Pair<GameMap.ObjectType,Room>, FiNpc>()
            fun getFor(location: Pair<GameMap.ObjectType, Room>) = register[location]
        }
        init {
            register[location] = this
        }
    }
    private val NPC_FIBEE = FiNpc("Fibee", GameMap.ObjectType.NPC_LOBBY to Room.LOBBY,
        NpcDialog.builder()
            .next("Hallo und willkommen im Büro der Finanz Informatik!" +
                " Mein Name ist Fibee und ich freue mich dich kennenzulernen!")
            .next("Als unser neuer Mitarbeiter wirst du heute die verschiedenen Themenbereiche kennenlernen. " +
                "Freust du dich schon? Ich mich auf jeden Fall!")
            .next("Hinter mir befinden sich die Türen der jeweiligen Büros, dort werden meine Kollegen bereits auf dich warten.")
            .next("Wenn du fertig bist mit deinen Einstiegsaufgaben, bekommst du ein Zertifikat von mir!")
            .build(), true)

    private val NPC_AE_1: FiNpc = FiNpc(
        "Moritz",
        GameMap.ObjectType.NPC_ROOM_FIRST to Room.AE,
        NpcDialog.builder()
            .next("Moin! Ich bin Moritz und bin hier für das Bauen von Oberflächen für Sparkassenapps verantwortlich.")
            .next(
                "Ich habe hier gerade noch eine Aufgabe zu lösen, kannst du mir dabei helfen?",
                action = buildTaskAction(TaskType.GUI) { NPC_AE_1 }
            )
            .next("Wow, das sieht echt gut aus! Danke für deine Hilfe!",
                condition = buildTaskDoneCondition { NPC_AE_1 })
            .build(),
    )

    private val NPC_AE_2: FiNpc = FiNpc(
        "Andreas",
        GameMap.ObjectType.NPC_ROOM_SECOND to Room.AE,
        NpcDialog.builder()
            .next("Hallo, wie gehts dir? Ich bin Andreas und ich bin hier einer der Anwendungsentwickler.")
            .next(
                "Ich baue gerade einen neuen Code aber da muss irgendwo ein Fehler sein... Kannst du mir helfen?",
                action = buildTaskAction(TaskType.PROGRAMMING) { NPC_AE_2 }
            )
            .next("Super, jetzt klappt alles, du hast ein gutes Auge!",
                condition = buildTaskDoneCondition { NPC_AE_2 })
            .build(),
    )

    private val NPC_AE_3: FiNpc = FiNpc(
        "Robert",
        GameMap.ObjectType.NPC_ROOM_THIRD to Room.AE,
        NpcDialog.builder()
            .next("Guten Tag! Ich bin Robert und sitze momentan am Implementieren eines neuen Features für eine neue Sparkassenfunktion.")
            .next(
                "Ich habe hier mehrere Ideen wie man das umsetzten kann, was denkst du ist die beste Lösung?",
                action = buildTaskAction(TaskType.FEATURE) { NPC_AE_3 }
            )
            .next("Ich wusste doch dass du die richtige Antwort hattest!",
                condition = buildTaskDoneCondition { NPC_AE_3 })
            .build(),
    )

    private val NPC_SI_1: FiNpc = FiNpc(
        "Leonhard",
        GameMap.ObjectType.NPC_ROOM_FIRST to Room.SI,
        NpcDialog.builder()
            .next("Hallo und willkommen bei den Systemintegratoren! Ich bin Leonhard und habe schon etwas für dich vorbereitet!")
            .next(
                "Wir Systemintegratoren machen vieles verschiedenes und heute hab ich dir mal einen Rackserver mitgebracht. Kannst du ihn für mich zusammenbauen?",
                action = buildTaskAction(TaskType.HARDWARE) { NPC_SI_1 }
            )
            .next("Ich glaube du könntest ein Händchen für sowas haben... Gut gemacht!",
                condition = buildTaskDoneCondition { NPC_SI_1 })
            .build(),
    )

    private val NPC_SI_2: FiNpc = FiNpc(
        "Michel",
        GameMap.ObjectType.NPC_ROOM_SECOND to Room.SI,
        NpcDialog.builder()
            .next("Hi ich bin Michel! Ich bastel hier gerade an den Verbindung zwischen mehreren Computern rum.")
            .next(
                "Willst du mir hier kurz helfen?",
                action = buildTaskAction(TaskType.WIRING) { NPC_SI_2 }
            )
            .next("Jap, das sieht gut aus, gute Arbeit!",
                condition = buildTaskDoneCondition { NPC_SI_2 })
            .build(),
    )

    private val NPC_SI_3: FiNpc = FiNpc(
        "Paul",
        GameMap.ObjectType.NPC_ROOM_THIRD to Room.SI,
        NpcDialog.builder()
            .next("Moin, ich bin Paul, du bist neu hier oder?")
            .next(
                "Ich hab hier ein paar Netzwerkfehler bekommen beim verbinden zu unserem Server. Kannst du herausfinden wieso?",
                action = buildTaskAction(TaskType.NETWORK) { NPC_SI_3 }
            )
            .next("Du hast mich echt gerettet, vielen Dank!",
                condition = buildTaskDoneCondition { NPC_SI_3 })
            .build(),
    )

    private val NPC_CO_1: FiNpc = FiNpc(
        "Philipp",
        GameMap.ObjectType.NPC_ROOM_FIRST to Room.CO,
        NpcDialog.builder()
            .next("Hallo und willkommen bei den Consultants! Ich bin Philipp begleite dich gleich mit in den Requirementprozess!")
            .next(
                "In der folgenden Aufgabe möchten wir eine neue Banking-Funktion mit eigener Website bauen, kannst du mir helfen die Punkte der Wichtigkeit zuzuordnen?",
                action = buildTaskAction(TaskType.REQUIREMENT) { NPC_CO_1 }
            )
            .next("Solide Arbeit, sehr schön!",
                condition = buildTaskDoneCondition { NPC_CO_1 })
            .build(),
    )

    private val NPC_CO_2: FiNpc = FiNpc(
        "Diana",
        GameMap.ObjectType.NPC_ROOM_SECOND to Room.CO,
        NpcDialog.builder()
            .next("Hallo ich bin Diana, ich freue mich dich kennen zu lernen!")
            .next("Okay zu deiner Aufgabe: Stell dir vor du bist IT-Berater bei einer Sparkasse und wir brauchen ein sicheres neues Online-Banking-System...")
            .next(
                "... und das nicht erst in 10 Jahren! Du hast vier Optionen, lies sie durch, denk nach und wähle die beste Lösung für den Kunden!",
                action = buildTaskAction(TaskType.TECHNOLOGY) { NPC_CO_2 }
            )
            .next("Richtige Wahl, danke für deine Unterstützung!",
                condition = buildTaskDoneCondition { NPC_CO_2 })
            .build(),
    )

    private val NPC_CO_3: FiNpc = FiNpc(
        "Frank",
        GameMap.ObjectType.NPC_ROOM_THIRD to Room.CO,
        NpcDialog.builder()
            .next("Tach, Frank mein Name.")
            .next("Im Moment habe ich noch nichts für dich...")
            .build(),
    )

    private fun buildTaskDoneCondition(npc: () -> FiNpc): () -> Boolean = { npc().taskDone }
    private fun buildTaskAction(task: TaskType, npc: () -> FiNpc): () -> Unit = {
        val talking = currentTalking!!
        currentDialog!!.hide()
        Task.startTask(task) {
            npc().taskDone = true
            npc().dialog.tryAdvance()
            if(Task.hasAllTasksFinished()){
                GManager.stage.addActor(EndCard())
            }else talkTo(talking)
        }
    }

    // -=- Rendering and Logic

    private var currentTalking: Npc? = null
    private var currentRoom = Room.LOBBY
    private var currentTarget: GameMap.ObjectType? = null
    private var currentDialog: NpcDialogActor? = null

    private fun interact(){
        if (currentTarget != null && currentTarget!!.isNpc()){
            talkTo(metaMap.npcs[metaMap.getObjectFromType(currentTarget!!)]!!.second)
            return
        }
        when(currentTarget){
            GameMap.ObjectType.DOOR_ENTER_AE -> enterRoom(Room.AE)
            GameMap.ObjectType.DOOR_ENTER_SI -> enterRoom(Room.SI)
            GameMap.ObjectType.DOOR_ENTER_CO -> enterRoom(Room.CO)
            GameMap.ObjectType.DOOR_ROOM_EXIT -> enterRoom(Room.LOBBY)
            else -> return
        }
    }

    private fun enterRoom(room: Room){
        if(NPC_FIBEE.dialog.getCurrentProgress() == 0){
            Assets.SOUND_DOOR_LOCKED.asset.play(0.25f)
            return
        }
        if(room == Room.LOBBY){
            setPlayerPosition(metaMap.lobbySpawn.x, metaMap.lobbySpawn.y)
        }else{
            setPlayerPosition(metaMap.roomSpawn.x, metaMap.roomSpawn.y)
        }
        currentRoom = room
        Assets.SOUND_DOOR.asset.play(0.1f)
    }

    private fun talkTo(npc: Npc) {
        currentTalking = npc
        val player = Vector2(human.x + human.width * 0.5f, human.y + human.height * 0.5f)
        val pos = Vector2(npc.x + npc.width * 0.5f, npc.y + npc.height * 0.5f)
        val face = Face.fromTo(pos, player)
        npc.talk(face)
        currentDialog = NpcDialogActor()
        GManager.stage.addActor(currentDialog)
    }

    private fun getNpcName(type: GameMap.ObjectType): String {
        return when (type) {
            GameMap.ObjectType.NPC_LOBBY -> "Fibee"
            GameMap.ObjectType.NPC_ROOM_FIRST -> {
                when (currentRoom) {
                    Room.AE -> "Moritz"
                    Room.SI -> "Leonhard"
                    Room.CO -> "Philipp"
                    else -> "Mitarbeiter"
                }
            }
            GameMap.ObjectType.NPC_ROOM_SECOND -> {
                when (currentRoom) {
                    Room.AE -> "Andreas"
                    Room.SI -> "Michel"
                    Room.CO -> "Diana"
                    else -> "Mitarbeiter"
                }
            }
            GameMap.ObjectType.NPC_ROOM_THIRD -> {
                when (currentRoom) {
                    Room.AE -> "Robert"
                    Room.SI -> "Paul"
                    Room.CO -> "Frank"
                    else -> "Mitarbeiter"
                }
            }
            else -> "Mitarbeiter"
        }
    }

    private fun getHeaderText(type: GameMap.ObjectType): String {
        return if(type.isNpc()){
            "Mit ${getNpcName(type)} sprechen."
        }else{
            when(type){
                GameMap.ObjectType.DOOR_ROOM_EXIT -> "Zurück zur Lobby."
                GameMap.ObjectType.DOOR_ENTER_AE -> "Büro der Anwendungsentwickler."
                GameMap.ObjectType.DOOR_ENTER_SI -> "Büro der Systemintegratoren"
                GameMap.ObjectType.DOOR_ENTER_CO -> "Büro der Consultants."
                else -> "Was befindet sich hinter dieser Tür?"
            }
        }
    }

    override fun render(delta: Float) {
        SkyScrollerBackground.clearBackground()

        if(Gdx.input.isKeyJustPressed(Keys.G)){
            val rndm = RandomXS128()
            val total = rndm.nextLong(TimeUnit.MINUTES.toMillis(11))
            GManager.stage.addActor(EndCard(total))
        }

        var moveX = joystick.knobPercentX
        var moveY = joystick.knobPercentY
        if(moveX != 0f && moveY != 0f) {
            val speed = sqrt(moveX * moveX + moveY * moveY)
            moveX = if(moveX > 0) speed else -speed
            moveY = if(moveY > 0) speed else -speed
        }
        moveX *= PLAYER_SPEED * delta
        moveY *= PLAYER_SPEED * delta
        if(moveX != 0f || moveY != 0f)checkCollisions(moveX, moveY)

        viewport.apply()
        mapRenderer.setView(viewport.camera as OrthographicCamera?)
        mapRenderer.batch.begin()
        for(layer in mapRenderer.map.layers){
            if(layer !is TiledMapTileLayer)continue
            mapRenderer.renderTileLayer(layer)
            if(layer.name == "furniture"){
                renderPeople(delta)
            }
        }

        val newTarget = getTargetedInteractable()
        if(newTarget != null && currentTarget != newTarget) {
            header.show(getHeaderText(newTarget))
        }else if(currentTarget != null && newTarget == null){
            header.hide()
        }
        currentTarget = newTarget

        if(currentTarget != null){
            val obj = metaMap.getObjectFromType(currentTarget!!)
            SelectArrow.setPosition(obj.x + obj.width * 0.5f - SelectArrow.width * .5f, obj.y + obj.rectangle.height)
            SelectArrow.act(delta)
            SelectArrow.draw(mapRenderer.batch, 1.0f)
        }

        mapRenderer.batch.end()



    }

    private fun renderPeople(delta: Float) {
        human.frameMovement.set(joystick.knobPercentX, joystick.knobPercentY)
        human.act(delta)
        human.draw(mapRenderer.batch, 1.0f)

        metaMap.renderNPCs(mapRenderer.batch, delta)
    }

    override fun resize(width: Int, height: Int) = viewport.update(width,height)

    override fun dispose() {
        mapRenderer.dispose()
        GManager.stage.root.removeActor(actor)
    }

    // -=- Player handling -=-

    fun setPlayerPosition(x: Float, y: Float){
        viewport.camera.position.set(x + human.width * .5f,y + human.height * .5f,0f)
        human.setPosition(x,y)
    }

    // -=- Room handling -=-

    private val tmp = Rectangle()
    private val tmp2 = Rectangle()
    private fun getTargetedInteractable(): GameMap.ObjectType? {
        tmp.set(human.x, human.y, human.width, human.height)
        tmp2.set(human.x + human.face.dir.x, human.y + human.face.dir.y, human.width, human.height)
        tmp.merge(tmp2)
        return metaMap.getTargetedObject(tmp)
    }

    private fun teleportToLobby(){
        val spawn = metaMap.lobbySpawn.point
        setPlayerPosition(spawn.x, spawn.y)
    }

    private fun teleportToRoom(){
        val spawn = metaMap.roomSpawn.point
        setPlayerPosition(spawn.x, spawn.y)
    }



    // -=- Collision detection -=-

    private val collisionRect = Rectangle(0f, 0f, WORLD_UNIT, WORLD_UNIT)
    private val tileRect = Rectangle(0f,0f,WORLD_UNIT,WORLD_UNIT)

    /**
     * This collision detection and resolution algorithm is very cheap and expects the two following conditions:
     * - The player is not already in collision
     * - The player does not move more than 1 tile
     * The detection and correction is axis based (x-axis first).
     */
    private fun checkCollisions(velX: Float, velY: Float) {

        var playerX = human.x
        var playerY = human.y

        // --- X AXIS ---
        playerX += velX
        collisionRect.setPosition(playerX, playerY)

        resolveAxis(collisionRect, true)?.let { tileX ->
            playerX = if (velX > 0) {
                tileX - human.width
            } else {
                tileX + WORLD_UNIT
            }
            collisionRect.setPosition(playerX, playerY)
        }

        // --- Y AXIS ---
        playerY += velY
        collisionRect.setPosition(playerX, playerY)

        resolveAxis(collisionRect, false)?.let { tileY ->
            playerY = if (velY > 0) {
                tileY - human.height
            } else {
                tileY + WORLD_UNIT
            }
        }

        setPlayerPosition(playerX, playerY)
    }

    private fun resolveAxis(rect: Rectangle, isX: Boolean): Float? {
        val col = (rect.x * INV_WORLD_UNIT).toInt()
        val row = (rect.y * INV_WORLD_UNIT).toInt()

        for (layer in mapRenderer.map.layers) {
            if (layer !is TiledMapTileLayer) continue
            if (!isCollisionLayer(layer)) continue

            for (y in row until row + 3) {
                for (x in col until col + 3) {
                    layer.getCell(x, y) ?: continue

                    tileRect.setPosition(
                        x * WORLD_UNIT,
                        y * WORLD_UNIT
                    )

                    if (rect.overlaps(tileRect)) {
                        return if (isX) tileRect.x else tileRect.y
                    }
                }
            }
        }
        return null
    }

    private fun isCollisionLayer(layer: MapLayer): Boolean{
        return when(layer.name){
            "walls", "furniture" -> true
            else -> false
        }
    }


}
