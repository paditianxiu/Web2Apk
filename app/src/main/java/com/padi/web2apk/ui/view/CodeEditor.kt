package com.padi.web2apk.ui.view

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.github.rosemoe.sora.langs.java.JavaLanguage
import io.github.rosemoe.sora.text.Content
import io.github.rosemoe.sora.widget.CodeEditor

class CodeEditorState(initialContent: Content = Content()) {
    var editor: CodeEditor? by mutableStateOf(null)
    var content by mutableStateOf(initialContent)

    fun setText(content: Content) {
        this.content = content
        editor?.setText(content)
    }

    fun getText(): String = editor?.text?.toString() ?: content.toString()
}

private fun setCodeEditorFactory(
    context: Context, state: CodeEditorState
): CodeEditor {
    val editor = CodeEditor(context)
    editor.apply {
        setText(state.content)
        typefaceText = Typeface.MONOSPACE
        setEditorLanguage(JavaLanguage())
    }
    state.editor = editor
    return editor
}

@Composable
fun rememberCodeEditorState(initialContent: Content = Content()): CodeEditorState {
    return remember { CodeEditorState(initialContent) }
}



@Composable
fun CodeEditor(
    modifier: Modifier = Modifier,
    state: CodeEditorState = rememberCodeEditorState()
) {
    val context = LocalContext.current

    LaunchedEffect(state.content) {
        state.editor?.setText(state.content)
    }

    AndroidView(
        factory = {
            val editor = setCodeEditorFactory(context = context, state = state)
            state.editor = editor
            editor
        },
        modifier = modifier,
        onRelease = {
            it.release()
            state.editor = null
        }
    )
}