package com.example.keepnote

import android.content.Context
import android.view.LayoutInflater
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton

object AppUtil {

    fun showExitDialog(
        context: Context,
        title: String,
        message: String,
        cancelText: String? = null,
        confirmText: String? = null,
        onConfirm: () -> Unit)
    {
        val view = LayoutInflater.from(context).inflate(R.layout.custom_dialogue, null)

        val dialog = AlertDialog.Builder(context, R.style.CustomDialogTheme)
            .setView(view)
            .setCancelable(false)
            .create()

        val titleText = view.findViewById<TextView>(R.id.title)
        val messageText = view.findViewById<TextView>(R.id.message)
        val cancelBtn = view.findViewById<TextView>(R.id.cancelBtn)
        val confirmBtn = view.findViewById<TextView>(R.id.confirmBtn)


        titleText.text = title
        messageText.text = message

        confirmBtn.text = confirmText ?: "Yes"
        cancelBtn.text = cancelText ?: "Cancel"

        cancelBtn.setOnClickListener {
            dialog.dismiss()
        }
        confirmBtn.setOnClickListener {
            onConfirm()
            dialog.dismiss()
        }

        dialog.show()
    }
}