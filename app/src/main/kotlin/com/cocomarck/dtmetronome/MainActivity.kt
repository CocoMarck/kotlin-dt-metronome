package com.cocomarck.dtmetronome

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.graphics.drawable.shapes.Shape

// core
import com.cocomarck.dtmetronome.core.DtMetronome
import com.cocomarck.dtmetronome.core.DtLoop
import com.cocomarck.dtmetronome.core.MetronomeSignals

class MainActivity: Activity() {

    private var dtMetronome: DtMetronome = DtMetronome()
    private var beatsButtons: MutableList<ImageButton> = mutableListOf()
    private lateinit var textView: TextView

    private fun buildBeatsButtons() {
        for (i: Int in 1..dtMetronome.beats){
            val button = ImageButton(this)
            button.setBackgroundResource( (R.drawable.button_off) )
            beatsButtons.add( button ) }
    }
    private fun removeBeatsButtons(){
        // Dependencias:
        // Que esten contenidos los items en el layout.
        // Que este agregado el recurso en onCreate
        for (i: ImageButton in beatsButtons){
            findViewById<LinearLayout>(R.id.beatsHorizontalLayout).removeView(i) }
    }

    fun update(dt: Double) {
        // Dependencias: `beatButtons` existentes.
        val signals: MetronomeSignals = dtMetronome.update(dt)

        // Cambiar color
        if (signals.firstStepOfBeat and (beatsButtons.size == dtMetronome.beats)) {
            for (i: Int in 1..beatsButtons.size) {
                val button: ImageButton = beatsButtons[i-1]
                if (i == signals.beat) {
                    button.setBackgroundResource(R.drawable.button_on) }
                else {
                    button.setBackgroundResource(R.drawable.button_off) } }

        }

        runOnUiThread {
            textView.text = (
                    "Beat: ${signals.beat} | Beats: ${dtMetronome.beats}\n" +
                            "CountDt: ${signals.countDt}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        textView = TextView(this).apply {
            text = "Delta Time Metronome"
            textSize = 24f
        }
        findViewById<LinearLayout>(R.id.beatsHorizontalLayout).addView(textView)

        dtMetronome.apply {
            bpm=120
            beats=4
        }
        val dtLoop: DtLoop = DtLoop(
            frameDuration = 1_000_000_000L / 30,
            onUpdate = { dt ->
                this.update(dt) }
        )
        Thread { dtLoop.run() }.start()

        // Visual beats
        buildBeatsButtons()
        for (i: ImageButton in beatsButtons){
            findViewById<LinearLayout>(R.id.beatsHorizontalLayout).addView(i)
        }

    }
}