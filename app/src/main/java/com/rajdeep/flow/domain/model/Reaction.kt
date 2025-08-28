package com.rajdeep.flow.domain.model

/**
 * Represents a reaction on a message in the domain layer.
 *
 * This is a clean data class that is decoupled from any data source implementation details.
 * A message would typically have a list of these Reaction objects associated with it.
 *
 * @param emoji The emoji character used for the reaction (e.g., "👍", "❤️").
 * @param count The total number of users who have applied this reaction.
 * @param userIds A list of user IDs who have applied this reaction. This is useful for
 * determining if the current user has already reacted.
 */
data class Reaction(
    val emoji: String,
    val count: Int,
    val userIds: List<String>
)
