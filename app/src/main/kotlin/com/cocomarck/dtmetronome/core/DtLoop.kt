package com.cocomarck.dtmetronome.core

import java.util.concurrent.locks.LockSupport

class DtLoop(
    private val frameDuration: Long = 1_000_000_000L / 30,
    private val onUpdate: (Double) -> Unit = {}) {

    private var lastTime: Long = 0L
    public var loop: Boolean = true

    fun run() {
        lastTime = System.nanoTime()
        while (loop) {
            val frameStart: Long = System.nanoTime()
            val dt: Double = (frameStart -lastTime) / 1_000_000_000.0
            lastTime = frameStart

            onUpdate(dt)

            val remaining = frameDuration - (System.nanoTime() -frameStart)
            if (remaining > 0) {
                LockSupport.parkNanos(remaining)  }
        }
    }
}