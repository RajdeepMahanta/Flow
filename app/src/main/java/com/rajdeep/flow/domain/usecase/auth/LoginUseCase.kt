package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.data.remote.firebase.auth.AuthResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * A use case for handling user login with email and password.
 *
 * Use cases encapsulate a single, specific piece of business logic. This class's only
 * responsibility is to orchestrate the login process. It depends on the AuthRepository
 * interface, not a concrete implementation, adhering to Clean Architecture principles.
 *
 * The `invoke` operator function allows an instance of this class to be called as if
 * it were a function, e.g., `loginUseCase(email, password)`.
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    /**
     * Executes the login business logic.
     *
     * @param email The user's email address.
     * @param password The user's password.
     * @return A Flow that emits the state of the authentication attempt (Loading, Success, or Error).
     * This method simply delegates the call to the repository, but it could contain
     * additional business logic, such as validation, if needed.
     */
    operator fun invoke(email: String, password: String): Flow<AuthResult> {
        // Here you could add business logic, e.g., validating the email format
        // before even attempting to call the repository.
        if (email.isBlank() || password.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(AuthResult.Error("Email and password cannot be empty."))
        }
        return authRepository.signInWithEmailPassword(email, password)
    }
}
