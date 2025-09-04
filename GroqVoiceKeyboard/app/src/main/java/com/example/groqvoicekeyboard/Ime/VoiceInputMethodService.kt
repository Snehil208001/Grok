// File Location: app/src/main/java/com/example/groqvoicekeyboard/ime/VoiceInputMethodService.kt

package com.example.groqvoicekeyboard.ime

import android.inputmethodservice.InputMethodService
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.example.groqvoicekeyboard.audio.AudioRecorder
import com.example.groqvoicekeyboard.data.repository.TranscriptionRepository
import com.example.groqvoicekeyboard.ui.KeyboardView
import com.example.groqvoicekeyboard.viewmodel.KeyboardViewModel

class VoiceInputMethodService : InputMethodService() {

    private lateinit var viewModel: KeyboardViewModel

    override fun onCreate() {
        super.onCreate()
        try {
            // Initialize all the components.
            val audioRecorder = AudioRecorder(applicationContext)
            val repository = TranscriptionRepository()
            viewModel = KeyboardViewModel(audioRecorder, repository)
        } catch (e: Exception) {
            // This will log the exact crash reason to Logcat
            Log.e("IME_CRASH", "Error during VoiceInputMethodService initialization", e)
        }
    }

    override fun onCreateInputView(): View {
        // Create a ComposeView to host our Jetpack Compose UI
        return ComposeView(this).apply {
            // Dispose of the composition when the view is detached
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            // Set the content of the ComposeView to our KeyboardView
            setContent {
                // Check if the viewModel was initialized before using it.
                if (::viewModel.isInitialized) {
                    KeyboardView(viewModel)
                }
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Pass the current InputConnection to the ViewModel
        // This is the crucial link for inserting text
        if (::viewModel.isInitialized) {
            viewModel.setInputConnection(currentInputConnection)
        }
    }
}