package com.example.keepnote

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.example.keepnote.databinding.CustomDialogueBinding
import androidx.core.graphics.drawable.toDrawable

class CustomConfirmDialog(
    private val title: String,
    private val message: String,
    private val cancelText: String? = null,
    private val confirmText: String? = null,
    private val onConfirm: () -> Unit
) : DialogFragment() {

    private var _binding: CustomDialogueBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CustomDialogueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set dynamic text
        binding.title.text = title
        binding.message.text = message

        binding.confirmBtn.text = confirmText ?: "Confirm"
        binding.cancelBtn.text = cancelText ?: "Cancel"

        // Cancel Button
        binding.cancelBtn.setOnClickListener {
            dismiss()
        }

        // Confirm Button
        binding.confirmBtn.setOnClickListener {
            onConfirm()
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()
        // Make the dialog background transparent so the CardView corners show
        dialog?.window?.apply {
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}