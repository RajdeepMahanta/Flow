package com.rajdeep.flow.data.remote.dto

import com.google.firebase.firestore.PropertyName

/**
 * Data Transfer Object (DTO) for user data from Firestore.
 *
 * This class represents the structure of a user document as it is stored in Firestore.
 * It's a plain data holder class used for serialization and deserialization of data
 * between the app and the remote database.
 *
 * Using a DTO separates your remote data structure from your app's internal domain model,
 * which is a core principle of Clean Architecture.
 *
 * Note the empty constructor: Firestore's automatic data mapping requires a no-argument
 * public constructor to instantiate the object. A data class with default values for all
 * properties provides this.
 *
 * @PropertyName is used if your Kotlin property name differs from the field name in Firestore.
 * For example, if your Firestore field is "avatar_url", you would write:
 * @get:PropertyName("avatar_url")
 * @set:PropertyName("avatar_url")
 * var avatarUrl: String? = null
 */
data class UserDto(
    val userId: String = "",
    val username: String = "",
    val avatarUrl: String? = null,
    val status: String = "Offline",
    val email: String = ""
)
