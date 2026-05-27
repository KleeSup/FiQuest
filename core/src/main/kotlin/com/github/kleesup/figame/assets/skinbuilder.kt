package com.github.kleesup.figame.assets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.ui.*
import com.badlogic.gdx.scenes.scene2d.ui.List
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import ktx.assets.toInternalFile
import ktx.freetype.generateFont
import ktx.scene2d.Scene2DSkin
import ktx.style.set

fun buildSkin(){
    val skin = Skin()
    Scene2DSkin.defaultSkin = skin

    //font
    val font = FreeTypeFontGenerator("font/Titillium-Regular.otf".toInternalFile()).generateFont {
        minFilter = Texture.TextureFilter.Linear
        magFilter = Texture.TextureFilter.Linear
        size = 12
        spaceY = 1
    }
    font.data.markupEnabled = true
    Scene2DSkin.defaultSkin["font"] = font
    val smallFont = FreeTypeFontGenerator("font/Titillium-Regular.otf".toInternalFile()).generateFont {
        minFilter = Texture.TextureFilter.Linear
        magFilter = Texture.TextureFilter.Linear
        size = 10
        spaceY = 1
    }
    smallFont.data.markupEnabled = true
    Scene2DSkin.defaultSkin["font-small"] = smallFont
    Scene2DSkin.defaultSkin["subtitle"] =
        FreeTypeFontGenerator("font/Titillium-Bold.otf".toInternalFile()).generateFont {
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
            size = 16
        }
    val title = FreeTypeFontGenerator("font/Titillium-Bold.otf".toInternalFile()).generateFont {
        minFilter = Texture.TextureFilter.Linear
        magFilter = Texture.TextureFilter.Linear
        size = 20
    }
    Scene2DSkin.defaultSkin["title-font"] = title
    val code = FreeTypeFontGenerator("font/JetBrainsMonoNL-SemiBold.ttf".toInternalFile()).generateFont {
        minFilter = Texture.TextureFilter.Linear
        magFilter = Texture.TextureFilter.Linear
        size = 12
    }.apply { data.markupEnabled = true }
    Scene2DSkin.defaultSkin["code-font"] = code
    val codeSmall = FreeTypeFontGenerator("font/JetBrainsMonoNL-SemiBold.ttf".toInternalFile()).generateFont {
        minFilter = Texture.TextureFilter.Linear
        magFilter = Texture.TextureFilter.Linear
        size = 10
    }.apply { data.markupEnabled = true }
    Scene2DSkin.defaultSkin["code-font-small"] = codeSmall


    //drawable
    loadDrawables(Scene2DSkin.defaultSkin)

    //label
    val labelStyle = Label.LabelStyle().apply {
        this.font = font
        this.fontColor = Color.BLACK
    }
    skin["default"] = labelStyle
    val labelStyleWhite = Label.LabelStyle().apply {
        this.font = font
        this.fontColor = Color.WHITE
    }
    skin["white"] = labelStyleWhite
    skin["white-small"] = Label.LabelStyle().apply {
        this.font = smallFont
        this.fontColor = Color.WHITE
    }

    val titleLabel = Label.LabelStyle().apply {
        this.font = title
        this.fontColor = Color.BLACK
    }
    skin["title"] = titleLabel
    val titleLabelWhite = Label.LabelStyle().apply {
        this.font = title
        this.fontColor = Color.WHITE
    }
    skin["title-white"] = titleLabelWhite
    skin["subtitle"] = Label.LabelStyle().apply {
        this.font = skin.getFont("subtitle")
        this.fontColor = Color.BLACK
    }
    skin["subtitle-white"] = Label.LabelStyle().apply {
        this.font = skin.getFont("subtitle")
        this.fontColor = Color.WHITE
    }
    skin["code"] = Label.LabelStyle().apply {
        this.font = code
        this.fontColor = Color.LIGHT_GRAY
    }
    skin["code-small"] = Label.LabelStyle().apply {
        this.font = codeSmall
        this.fontColor = Color.LIGHT_GRAY
    }

    //text field
    val textFieldStyle = TextField.TextFieldStyle().apply {
        this.font = font
        this.fontColor = Color.BLACK
    }
    skin["default"] = textFieldStyle
    skin["subtitle-white"] = TextField.TextFieldStyle().apply {
        this.font = skin.getFont("subtitle")
        this.fontColor = Color.WHITE
    }
    val textFieldStyleCode = TextField.TextFieldStyle().apply {
        this.font = code
        this.fontColor = Color.LIGHT_GRAY
        this.cursor = createSingleColorDrawable(Color.WHITE, 4, 1)
        this.selection = createSingleColorDrawable(Color(0f, 0f, 1f, 0.3f))
        this.background = createSingleColorDrawable(Color(0.17f, 0.17f, 0.16f, 1f)).apply {
            topHeight = 8f
            bottomHeight = 8f
            rightWidth = 8f
            leftWidth = 8f
        }
    }
    skin["code"] = textFieldStyleCode

    //text button
    val textButtonStyle = TextButton.TextButtonStyle().apply {
        this.font = font
        this.fontColor = Color.BLACK
        this.up = createSingleColorDrawable(Color.WHITE)
        this.down = createSingleColorDrawable(Color.LIGHT_GRAY)
    }
    skin["default"] = textButtonStyle
    skin["btn-subtitle"] = TextButton.TextButtonStyle().apply {
        this.font = Scene2DSkin.defaultSkin.getFont("subtitle")
        this.fontColor = Color.BLACK
        this.up = createSingleColorDrawable(Color.WHITE)
        this.down = createSingleColorDrawable(Color.LIGHT_GRAY)
        this.disabled = this.up
        this.disabledFontColor = Color.GRAY
    }
    skin["btn-subtitle-white"] = TextButton.TextButtonStyle().apply {
        this.font = Scene2DSkin.defaultSkin.getFont("subtitle")
        this.fontColor = Color.WHITE
        this.up = createSingleColorDrawable(Color.DARK_GRAY)
        this.down = createSingleColorDrawable(Color.GRAY)
        this.disabled = this.up
        this.disabledFontColor = Color.GRAY
    }
    skin["btn-white"] = TextButton.TextButtonStyle().apply {
        this.font = font
        this.fontColor = Color.WHITE
        this.up = createSingleColorDrawable(Color.DARK_GRAY)
        this.down = createSingleColorDrawable(Color.GRAY)
        this.disabled = this.up
        this.disabledFontColor = Color.GRAY
    }
    skin["dialog"] = TextButton.TextButtonStyle().apply {
        this.font = skin.getFont("subtitle")
        this.fontColor = Color.WHITE
        this.up = createSingleColorDrawable(Color.RED)
        this.down = createSingleColorDrawable(Color.RED.cpy().apply { a = 0.5f })
        this.disabled = this.up
        this.disabledFontColor = Color.GRAY
    }

    //joystick
    val joystickStyle = Touchpad.TouchpadStyle().apply {
        this.background = TextureRegionDrawable(Texture("skin/joystick_circle_pad_d_small.png"))
        this.knob = TextureRegionDrawable(Texture("skin/joystick_circle_nub_c_small.png"))
    }
    skin["default"] = joystickStyle

    //scroll pane is just empty
    skin["default"] = ScrollPane.ScrollPaneStyle()

    //drop list
    skin["default"] = List.ListStyle().apply {
        this.font = font
        this.background = createSingleColorDrawable(Color.WHITE)
        this.over = createSingleColorDrawable(Color.GRAY)
    }

    //dialog
    skin["default"] = Window.WindowStyle().apply {
        this.background = createSingleColorDrawable(Color.SKY)
        this.titleFont = title
        this.titleFontColor = Color.WHITE
    }

}

private fun loadDrawables(skin: Skin){
    val t = Drawable::class.java
    val fiDrawable = TextureRegionDrawable(createSpotGradientTexture(
        100,200,
        Color.FIREBRICK, Color.PURPLE,
        0f, 0f))
    skin.add("fi",
        fiDrawable, t)
    skin.add("white",
        createSingleColorDrawable(Color.WHITE), t)
    skin.add("red",
        createSingleColorDrawable(Color.RED), t)
    skin.add("green",
        createSingleColorDrawable(Color.GREEN), t)
    skin.add("light-gray",
        createSingleColorDrawable(Color.LIGHT_GRAY), t)
    skin.add("sparkasse",
        TextureRegionDrawable(Texture("skin/Sparkassen-S.png")), t)
    skin.add("return",
        TextureRegionDrawable(Texture("skin/return_icon.png")), t)
    skin.add("circuit",
        TextureRegionDrawable(Texture("skin/circuit.png")), t)

    skin.add("rack", TextureRegionDrawable(Texture("hardware/chassis.png")), t)
    skin.add("cpu", TextureRegionDrawable(Texture("hardware/cpu.png")), t)
    skin.add("ssd", TextureRegionDrawable(Texture("hardware/m2ssd.png")), t)
    skin.add("psu", TextureRegionDrawable(Texture("hardware/psu750w.png")), t)
    skin.add("ram", TextureRegionDrawable(Texture("hardware/ram.png")), t)

    skin.add("cloud-server",
        TextureRegionDrawable(Texture("skin/cloud_server.png")), t)
    skin.add("letter",
        TextureRegionDrawable(Texture("skin/letter.png")), t)

    skin.add("bg-gray", createSingleColorDrawable(Color.GRAY.cpy().apply { a = 0.5f }), t)

    skin.add("pointer", TextureRegionDrawable(Texture("skin/pointer.png")), t)

    skin.add("dialog-bg", TextureRegionDrawable(Texture("skin/dialog_bg.png")), t)

    skin.add("logo-icon", TextureRegionDrawable(Texture("skin/finanz_informatik_icon.png")), t)
    skin.add("logo", TextureRegionDrawable(Texture("skin/finanz_informatik.png")), t)
}
