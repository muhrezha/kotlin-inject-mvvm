package co.id.rezha.professional.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import co.id.rezha.professional.R

class WarningDialog : DialogFragment() {

    private var title: String = ""
    private var message: String = ""
    private var buttonText: String = ""
    private var onConfirm: (() -> Unit)? = null

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_MESSAGE = "message"
        private const val ARG_BUTTON_TEXT = "button_text"

        fun newInstance(
            title: String,
            message: String,
            buttonText: String = "Mengerti"
        ): WarningDialog {
            val args = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_MESSAGE, message)
                putString(ARG_BUTTON_TEXT, buttonText)
            }
            return WarningDialog().apply {
                arguments = args
            }
        }

        fun show(
            context: Context,
            title: String,
            message: String,
            buttonText: String = "Mengerti",
            onConfirm: (() -> Unit)? = null
        ) {
            if (context is androidx.fragment.app.FragmentActivity) {
                val dialog = WarningDialog().apply {
                    this.title = title
                    this.message = message
                    this.buttonText = buttonText
                    this.onConfirm = onConfirm
                }
                dialog.show(context.supportFragmentManager, "WarningDialog")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString(ARG_TITLE) ?: ""
            message = it.getString(ARG_MESSAGE) ?: ""
            buttonText = it.getString(ARG_BUTTON_TEXT) ?: "Mengerti"
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_warning, null)

        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val btnConfirm = view.findViewById<Button>(R.id.btnConfirm)

        tvTitle.text = title
        tvMessage.text = message
        btnConfirm.text = buttonText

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