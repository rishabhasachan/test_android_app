package com.example.test_android_app

// MainActivity is the single screen of this simple app.
// It lets the user pick an MP3 file from storage and play/pause/stop it.
//
// Concepts shown in this file (use this as a study guide):
// - Activity: a single focused thing the user can do (a screen)
// - ViewBinding: type-safe access to views from the XML layout
// - Activity Result API: modern way to start another activity and get a result
// - MediaPlayer: Android framework class for simple audio playback
// - Content URI: a reference to a file provided by another app/provider

import android.app.Activity
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.test_android_app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    // We keep a reference to MediaPlayer so we can control playback
    private var mediaPlayer: MediaPlayer? = null

    // Register a launcher that will open the system file picker
    // and give us a result when the user picks a file or cancels.
    private val pickAudio = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                // If we got a valid file URI, start playing it
                playUri(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflate the layout and get a binding object to access views
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Button to open the file picker
        binding.buttonPick.setOnClickListener {
            openAudioPicker()
        }

        // Button to play or pause the current audio
        binding.buttonPlayPause.setOnClickListener {
            togglePlayPause()
        }

        // Button to stop and release the player
        binding.buttonStop.setOnClickListener {
            stopPlayback()
        }
    }

    private fun openAudioPicker() {
        // ACTION_OPEN_DOCUMENT is the modern SAF (Storage Access Framework)
        // approach to let the user pick a file that your app can read.
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            // Prefer MP3, but we also allow general audio to be flexible.
            type = "audio/mpeg"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("audio/mpeg", "audio/*"))
        }
        pickAudio.launch(intent)
    }

    private fun playUri(uri: Uri) {
        // Stop any currently playing audio and release previous resources
        stopPlayback()

        // Persist read permission in case the user picked a document URI
        contentResolver.takePersistableUriPermissionSafely(uri)

        val player = MediaPlayer()
        // Tell MediaPlayer we are playing music; this helps Android manage audio focus
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        // Provide the URI to the player; MediaPlayer will read from the content resolver
        player.setDataSource(this, uri)
        player.setOnPreparedListener {
            it.start()
            binding.buttonPlayPause.text = getString(R.string.pause)
        }
        player.setOnCompletionListener {
            binding.buttonPlayPause.text = getString(R.string.play)
        }
        // Use prepareAsync so we don't block the UI thread while loading the file
        player.prepareAsync()
        mediaPlayer = player
    }

    private fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            binding.buttonPlayPause.text = getString(R.string.play)
        } else {
            player.start()
            binding.buttonPlayPause.text = getString(R.string.pause)
        }
    }

    private fun stopPlayback() {
        // Safely stop and release the current MediaPlayer if it exists
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
            } catch (_: IllegalStateException) {}
            player.reset()
            player.release()
        }
        mediaPlayer = null
        binding.buttonPlayPause.text = getString(R.string.play)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Always release player resources when the Activity is destroyed
        stopPlayback()
    }
}

private fun android.content.ContentResolver.takePersistableUriPermissionSafely(uri: Uri) {
    try {
        val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        takePersistableUriPermission(uri, takeFlags)
    } catch (_: SecurityException) {
        // Not a persisted document; ignore (e.g., a simple file path from another source)
    }
}


