package com.doremiao.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.Pitch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class InstrumentSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .build()

    private val sampleIdByKey = ConcurrentHashMap<String, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingPlay = ConcurrentHashMap<Int, Boolean>()

    @Volatile
    private var lastStreamId: Int = 0
    private var sequenceJob: Job? = null

    init {
        soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0) {
                loadedSampleIds.add(sampleId)
                if (pendingPlay.remove(sampleId) == true) {
                    lastStreamId = pool.play(sampleId, 1f, 1f, 1, 0, 1f)
                }
            }
        }
    }

    fun preloadInstrument(instrument: Instrument) {
        scope.launch {
            for (pitch in Pitch.ALL_SUPPORTED) {
                ensureLoaded(pitch, instrument)
            }
        }
    }

    fun preloadAll() {
        scope.launch {
            for (instrument in Instrument.entries) {
                for (pitch in Pitch.ALL_SUPPORTED) {
                    ensureLoaded(pitch, instrument)
                }
            }
        }
    }

    fun playNote(pitch: Pitch, instrument: Instrument, stopPrevious: Boolean = false) {
        sequenceJob?.cancel()
        playSingleInternal(pitch, instrument, stopPrevious)
    }

    fun playReferenceThenTarget(
        referencePitch: Pitch,
        targetPitch: Pitch,
        instrument: Instrument,
        gapMs: Long = 820L,
        onTargetStart: (() -> Unit)? = null
    ) {
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            playSingleInternal(referencePitch, instrument, stopPrevious = true)
            delay(gapMs)
            onTargetStart?.invoke()
            playSingleInternal(targetPitch, instrument, stopPrevious = false)
        }
    }

    fun stopAll() {
        sequenceJob?.cancel()
        if (lastStreamId != 0) {
            soundPool.stop(lastStreamId)
            lastStreamId = 0
        }
    }

    fun release() {
        sequenceJob?.cancel()
        soundPool.release()
    }

    private fun playSingleInternal(pitch: Pitch, instrument: Instrument, stopPrevious: Boolean) {
        if (stopPrevious && lastStreamId != 0) {
            soundPool.stop(lastStreamId)
        }
        val sampleId = ensureLoaded(pitch, instrument) ?: return
        if (sampleId in loadedSampleIds) {
            lastStreamId = soundPool.play(sampleId, 1f, 1f, 1, 0, 1f)
        } else {
            pendingPlay[sampleId] = true
        }
    }

    private fun ensureLoaded(pitch: Pitch, instrument: Instrument): Int? {
        val key = "${instrument.assetFolder}/${pitch.assetFileName}"
        sampleIdByKey[key]?.let { return it }
        return try {
            val afd = appContext.assets.openFd("audio/$key")
            val id = soundPool.load(afd, 1)
            afd.close()
            sampleIdByKey[key] = id
            id
        } catch (_: Exception) {
            null
        }
    }
}
