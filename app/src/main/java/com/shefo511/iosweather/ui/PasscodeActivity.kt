package com.shefo511.iosweather.ui

import android.os.Bundle
import android.widget.Toast
import com.shefo511.iosweather.security.PinVault

/** Change passcode: current, new, confirm. */
class PasscodeActivity : GlassActivity() {
    private var step = 0
    private var next = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        val prefs = getSharedPreferences("secure_pin", MODE_PRIVATE)
        val vault = PinVault(prefs)
        lateinit var pad: PasscodeView
        pad = PasscodeView(this, { finish() }) { pin ->
            when (step) {
                0 -> kotlin.concurrent.thread {
                    val ok = vault.tryPin(prefs, pin)
                    runOnUiThread {
                        if (ok) { step = 1; pad.ask("Enter New Passcode") }
                        else pad.ask("Enter Old Passcode", true)
                    }
                }
                1 -> { next = pin; step = 2; pad.ask("Verify New Passcode") }
                else -> if (pin == next) {
                    vault.setPin(pin.toCharArray())
                    Toast.makeText(this, "Passcode changed", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    step = 1
                    pad.ask("Enter New Passcode", true)
                }
            }
        }
        insets(pad)
        pad.ask("Enter Old Passcode")
        setContentView(pad)
    }
}
