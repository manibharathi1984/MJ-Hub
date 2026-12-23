package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private fun folderPickerIntent() = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
    addFlags(
        Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
            Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
    )
}

/**
 * SAF folder picker that returns the picker's grant flags alongside the tree URI,
 * so the caller can persist exactly the access the system granted.
 */
@Composable
fun rememberFolderPicker(onPicked: (treeUri: Uri, grantFlags: Int) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val uri = data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            onPicked(uri, data?.flags ?: 0)
        }
    }
    return {
        launcher.launch(folderPickerIntent())
    }
}

/**
 * Continuous multi-folder setup flow. Android's standard ACTION_OPEN_DOCUMENT_TREE contract
 * returns one directory per picker result, so after each successful selection the next picker
 * opens automatically. Cancelling the picker ends the flow.
 */
@Composable
fun rememberMultiFolderPicker(onPicked: (treeUri: Uri, grantFlags: Int) -> Unit): () -> Unit {
    var continuePicking by remember { mutableStateOf(false) }
    var reopenPicker by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val uri = data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            onPicked(uri, data?.flags ?: 0)
            if (continuePicking) reopenPicker = true
        } else {
            continuePicking = false
        }
    }

    LaunchedEffect(reopenPicker) {
        if (reopenPicker) {
            reopenPicker = false
            launcher.launch(folderPickerIntent())
        }
    }

    return {
        continuePicking = true
        launcher.launch(folderPickerIntent())
    }
}
