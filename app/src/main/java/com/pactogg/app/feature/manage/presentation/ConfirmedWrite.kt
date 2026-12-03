package com.pactogg.app.feature.manage.presentation

/** A dialog owns one write to the resource it showed. Dismissal or confirmation consumes it. */
internal class ConfirmedWrite(private var write: (() -> Unit)?) {
    fun dismiss() { write = null }
    fun confirm() {
        val action = write
        dismiss()
        action?.invoke()
    }
}
