package com.cocomarck.dtmetronome

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

// core
import com.cocomarck.dtmetronome.core.DtMetronome
import com.cocomarck.dtmetronome.core.DtLoop
import com.cocomarck.dtmetronome.core.MetronomeSignals

class MainActivity: Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val textView = TextView(this).apply {
            text = "DT Metronome"
            textSize = 24f
        }
        setContentView(textView)

        val dtMetronome: DtMetronome = DtMetronome().apply {
            bpm=120
            beats=4
        }
        val dtLoop: DtLoop = DtLoop(
            frameDuration = 1_000_000_000L / 30,
            onUpdate = { dt ->
                val signals: MetronomeSignals = dtMetronome.update(dt)

                runOnUiThread {
                    textView.text = (
                        "Beat: ${signals.beat} | Beats: ${dtMetronome.beats}\n" +
                        "CountDt: ${signals.countDt}")
                    }
            }
        )
        Thread { dtLoop.run() }.start()
    }
}