package com.github.kleesup.figame.teavm
import org.teavm.jso.JSBody

object HtmlKeyboard {

    @JSBody(params = ["initialText"], script = """
    if(window.openKeyboardJs) window.openKeyboardJs(initialText);
""")
    @JvmStatic
    external fun openKeyboard(initialText: String)

    @JSBody(script = """
    if(window.closeKeyboardJs) window.closeKeyboardJs();
""")
    @JvmStatic
    external fun closeKeyboard()

    @JSBody(params = ["initialText"], script = """
    if(window.openKeyboardJs) window.openKeyboardJs(initialText);
""")
    @JvmStatic
    external fun openKeyboardWithSync(initialText: String)

    @JSBody(script = """
    var t = window._teaVMKeyboardText;
    window._teaVMKeyboardText = null;
    return t || null;
""")
    @JvmStatic
    external fun getPendingText(): String?
}
