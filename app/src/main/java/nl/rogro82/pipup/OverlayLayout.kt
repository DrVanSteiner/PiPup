package nl.rogro82.pipup

import android.annotation.SuppressLint
import android.content.Context
import android.view.KeyEvent
import android.widget.FrameLayout

// full-screen overlay that hosts the popup; forwards the remote's back key while a popup with buttons is shown
@SuppressLint("ViewConstructor")
class OverlayLayout(context: Context) : FrameLayout(context) {
    var onBack: (() -> Unit)? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val handler = onBack
        if (handler != null && event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) {
                handler()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}
