package com.github.kleesup.figame.input

interface PlatformVerifier {

    companion object{
        var instance: PlatformVerifier = object : PlatformVerifier{
            override fun isMobile(): Boolean {
                return false
            }

            //on PC these do nothing
            override fun openKeyboard() {}
            override fun openKeyboardWithSync(textInput: String) {}
            override fun closeKeyboard() {}
            override fun getPendingText(): String? = null
        }
    }

    fun isMobile() : Boolean

    /**
     * Keyboard
     */
    fun openKeyboard()
    fun openKeyboardWithSync(textInput: String)
    fun closeKeyboard()
    fun getPendingText(): String?
}
