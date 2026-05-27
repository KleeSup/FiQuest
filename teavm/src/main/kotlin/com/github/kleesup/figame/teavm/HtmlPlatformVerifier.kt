package com.github.kleesup.figame.teavm

import com.github.kleesup.figame.input.PlatformVerifier

class HtmlPlatformVerifier : PlatformVerifier {
    override fun isMobile(): Boolean = BrowserUtils.isMobileDevice()
    override fun openKeyboard() = HtmlKeyboard.openKeyboard("")
    override fun openKeyboardWithSync(textInput: String) = HtmlKeyboard.openKeyboardWithSync( textInput)
    override fun closeKeyboard() = HtmlKeyboard.closeKeyboard()
    override fun getPendingText() = HtmlKeyboard.getPendingText()
}
