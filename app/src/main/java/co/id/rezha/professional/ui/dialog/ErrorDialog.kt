package co.id.rezha.professional.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import co.id.rezha.professional.R

class ErrorDialog : DialogFragment() {

    private var title: String = ""
    private var message: String = ""
    private var errorDetails: String? = null
    private var buttonText: String = ""
    private var onConfirm: (() -> Unit)? = null

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_MESSAGE = "message"
        private const val ARG_ERROR_DETAILS = "error_details"
        private const val ARG_BUTTON_TEXT = "button_text"

        fun newInstance(
            title: String,
            message: String,
            errorDetails: String? = null,
            buttonText: String = "Mengerti"
        ): ErrorDialog {
            val args = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_MESSAGE, message)
                putString(ARG_ERROR_DETAILS, errorDetails)
                putString(ARG_BUTTON_TEXT, buttonText)
            }
            return ErrorDialog().apply {
                arguments = args
            }
        }

        fun show(
            context: Context,
            title: String,
            message: String,
            errorDetails: String? = null,
            buttonText: String = "Mengerti",
            onConfirm: (() -> Unit)? = null
        ) {
            if (context is androidx.fragment.app.FragmentActivity) {
                val dialog = ErrorDialog().apply {
                    this.title = title
                    this.message = message
                    this.errorDetails = errorDetails
                    this.buttonText = buttonText
                    this.onConfirm = onConfirm
                }
                dialog.show(context.supportFragmentManager, "ErrorDialog")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString(ARG_TITLE) ?: ""
            message = it.getString(ARG_MESSAGE) ?: ""
            errorDetails = it.getString(ARG_ERROR_DETAILS)
            buttonText = it.getString(ARG_BUTTON_TEXT) ?: "Mengerti"
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_error, null)

        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val tvErrorDetails = view.findViewById<TextView>(R.id.tvErrorDetails)
        val tvShowDetails = view.findViewById<TextView>(R.id.tvShowDetails)
        val btnConfirm = view.findViewById<Button>(R.id.btnConfirm)

        tvTitle.text = title
        tvMessage.text = message
        btnConfirm.text = buttonText

        // Setup error details jika ada
        errorDetails?.let { details ->
            tvErrorDetails.text = details
            tvShowDetails.visibility = View.VISIBLE

            var isDetailsVisible = false
            tvShowDetails.setOnClickListener {
                isDetailsVisible = !isDetailsVisible
                tvErrorDetails.visibility = if (isDetailsVisible) View.VISIBLE else View.GONE
                tvShowDetails.text = if (isDetailsVisible)
                    getString(R.string.hide_details)
                else
                    getString(R.string.show_details)
            }
        }

        btnConfirm.setOnClickListener {
            onConfirm?.invoke()
            dismiss()
        }

        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setCancelable(false)
            .create()
    }
}