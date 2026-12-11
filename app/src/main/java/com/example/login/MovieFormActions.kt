package com.example.login

import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.OnBackPressedCallback
import android.widget.Button
import android.widget.TextView
import android.view.LayoutInflater
import android.view.View

// Shared warning dialog: same layout and drawables as dialog_remove_movie.xml.
private fun showFormWarning(
    context: Context,
    title: String,
    message: String,
    confirmText: String,
    cancelText: String? = null,
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val root = LayoutInflater.from(context).inflate(R.layout.dialog_form_warning, null)
    // Set yung title, message, at buttons depende sa warning.
    val dialog = AlertDialog.Builder(context).setView(root).create()
    root.findViewById<TextView>(R.id.tvFormWarningTitle).text = title
    root.findViewById<TextView>(R.id.tvFormWarningMessage).text = message
    val cancel = root.findViewById<Button>(R.id.btnCancelFormWarning)
    val confirm = root.findViewById<Button>(R.id.btnConfirmFormWarning)
    confirm.text = confirmText
    if (cancelText == null) {
        cancel.visibility = View.GONE
    } else {
        cancel.text = cancelText
        cancel.setOnClickListener {
            dialog.dismiss()
            onCancel()
        }
    }
    confirm.setOnClickListener {
        dialog.dismiss()
        onConfirm()
    }
    dialog.setCanceledOnTouchOutside(false)
    dialog.setOnCancelListener { onCancel() }
    dialog.show()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
}

// Warning bago i-discard yung unsaved inputs.
internal fun confirmDiscard(context: Context, discard: () -> Unit) {
    showFormWarning(
        context = context,
        title = "Discard changes?",
        message = "Your unsaved changes will be lost.",
        confirmText = "Discard",
        cancelText = "Keep editing",
        onConfirm = discard
    )
}

// Intercept Back or Cancel kung may unsaved changes.
internal fun AppCompatActivity.guardMovieForm(dirty: () -> Boolean, busy: () -> Boolean): () -> Unit {
    val leave = { if (!busy()) { if (dirty()) confirmDiscard(this) { finish() } else finish() } }
    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() { leave() }
    })
    return leave
}

// Check muna kung duplicate bago mag-save.
internal fun AppCompatActivity.checkDuplicate(movie: MovieItem, button: Button, proceed: () -> Unit) {
    button.isEnabled = false
    MovieStore(this).findDuplicate(movie.title).addOnSuccessListener { duplicate ->
        if (isFinishing || isDestroyed) return@addOnSuccessListener
        // User can still add kung intentional yung duplicate.
        if (duplicate) {
            showFormWarning(
                context = this,
                title = "Movie already in your library",
                message = "A movie with this title is already saved. Add another copy anyway?",
                confirmText = "Add anyway",
                cancelText = "Cancel",
                onCancel = { button.isEnabled = true },
                onConfirm = proceed
            )
        } else proceed()
    }.addOnFailureListener {
        if (!isFinishing && !isDestroyed) {
            button.isEnabled = true
            showFormWarning(
                context = this,
                title = "Could not check for duplicates",
                message = "Check your internet connection and try saving again.",
                confirmText = "OK"
            )
        }
    }
}

// Save movie and show loading state sa button.
internal fun AppCompatActivity.saveNewMovie(movie: MovieItem, button: Button) {
    val oldText = button.text
    button.isEnabled = false
    button.text = "Saving…"
    MovieStore(this).saveMovie(movie)
        .addOnSuccessListener {
            // Return to previous screen kapag successful yung save.
            if (!isFinishing && !isDestroyed) {
                setResult(android.app.Activity.RESULT_OK)
                finish()
            }
        }
        .addOnFailureListener { e ->
            if (!isFinishing && !isDestroyed) {
                // Keep the inputs para pwede mag-retry.
                button.text = oldText
                button.isEnabled = true
                showFormWarning(
                    context = this,
                    title = "Movie not saved",
                    message = "Your entries are still here. Check your connection and try again. ${e.message.orEmpty()}",
                    confirmText = "OK"
                )
            }
        }
}
