package com.example.groqvoicekeyboard.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.FileOutputStream

class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun start() {
        // Create the file to save the recording
        outputFile = File(context.cacheDir, "recording.m4a")

        // Initialize the MediaRecorder
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(FileOutputStream(outputFile).fd)

            try {
                prepare()
                start()
            } catch (e: Exception) {
                // Handle preparation/start error
                e.printStackTrace()
                // Clean up in case of failure
                recorder = null
                outputFile = null
            }
        }
    }

    fun stop(): File? {
        // Stop and release the recorder
        recorder?.apply {
            try {
                stop()
                release()
            } catch (e: Exception) {
                // Handle stop/release error
                e.printStackTrace()
            }
        }
        recorder = null

        // Return the file that was saved
        return outputFile
    }
}