package com.rajdeep.flow.utils

import android.util.Patterns

/**
 * A utility object for common input validation logic.
 */
object ValidationUtils {

    /**
     * Validates an email address.
     *
     * @param email The email string to validate.
     * @return True if the email is valid, false otherwise.
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Validates a password based on a minimum length requirement.
     *
     * @param password The password string to validate.
     * @param minLength The minimum required length for the password.
     * @return True if the password meets the length requirement, false otherwise.
     */
    fun isValidPassword(password: String, minLength: Int = 6): Boolean {
        return password.isNotBlank() && password.length >= minLength
    }
}
