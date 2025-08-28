package com.rajdeep.flow.utils

import android.content.Context
import android.widget.Toast

/**
 * A collection of useful Kotlin extension functions to simplify common tasks.
 */

/**
 * Shows a short Toast message.
 *
 * @param message The text to be displayed in the Toast.
 */
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
