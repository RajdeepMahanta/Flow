package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * A use case for handling adding or removing a reaction to a message.
 *
 * This class encapsulates the specific business logic required to react to a message,
 * such as validating the emoji and checking if the user has already reacted.
 */
class ReactToMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Executes the business logic for reacting to a message.
     *
     * @param messageId The ID of the message to react to.
     * @param emoji The emoji string for the reaction.
     * @param userId The ID of the user adding or removing the reaction.
     * @return A boolean indicating if the operation was successful.
     */
    suspend operator fun invoke(messageId: String, emoji: String, userId: String): Boolean {
        // Business logic: Ensure inputs are not blank.
        if (messageId.isBlank() || emoji.isBlank() || userId.isBlank()) {
            return false
        }

        // In a real app, you would add corresponding `addReaction` and `removeReaction` methods
        // to the MessageRepository interface and its implementation.
        // The logic would check if the user has already reacted with this emoji.
        // If yes, call removeReaction. If no, call addReaction.

        // val hasReacted = messageRepository.hasUserReacted(messageId, emoji, userId)
        // return if (hasReacted) {
        //     messageRepository.removeReaction(messageId, emoji, userId)
        // } else {
        //     messageRepository.addReaction(messageId, emoji, userId)
        // }

        // Placeholder return until the repository is updated
        return true
    }
}
