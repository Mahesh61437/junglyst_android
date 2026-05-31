package com.junglyst.customer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.junglyst.customer.sharedLogic.core.AppError
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences
import com.junglyst.customer.sharedLogic.domain.usecase.auth.ForgotPasswordUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.LoginAndSyncGuestCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.RegisterUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.onboarding.GetOnboardingPreferencesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.onboarding.SaveOnboardingPreferencesUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private enum class AuthStep {
    Intro,
    Login,
    Register,
    ForgotPassword,
    Preferences,
    Home,
}

@Composable
fun JunglystOnboardingFlow() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var currentStep by rememberSaveable { mutableStateOf(AuthStep.Intro) }

            val loginUseCase: LoginAndSyncGuestCartUseCase = koinInject()
            val registerUseCase: RegisterUseCase = koinInject()
            val forgotPasswordUseCase: ForgotPasswordUseCase = koinInject()
            val saveOnboardingPreferencesUseCase: SaveOnboardingPreferencesUseCase = koinInject()
            val getOnboardingPreferencesUseCase: GetOnboardingPreferencesUseCase = koinInject()

            var loading by remember { mutableStateOf(false) }
            var errorMessage by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            when (currentStep) {
                AuthStep.Intro -> IntroScreen(
                    onContinue = { currentStep = AuthStep.Login },
                    onSignIn = { currentStep = AuthStep.Login },
                )

                AuthStep.Login -> LoginScreen(
                    loading = loading,
                    errorMessage = errorMessage,
                    onLogin = { email, password ->
                        scope.launch {
                            loading = true
                            errorMessage = null
                            when (val result = loginUseCase(LoginAndSyncGuestCartUseCase.Params(email, password))) {
                                is AppResult.Success -> currentStep = AuthStep.Preferences
                                is AppResult.Failure -> errorMessage = result.error.toUiMessage()
                            }
                            loading = false
                        }
                    },
                    onCreateAccount = {
                        errorMessage = null
                        currentStep = AuthStep.Register
                    },
                    onForgotPassword = {
                        errorMessage = null
                        currentStep = AuthStep.ForgotPassword
                    },
                )

                AuthStep.Register -> RegisterScreen(
                    loading = loading,
                    errorMessage = errorMessage,
                    onRegister = { username, email, password ->
                        scope.launch {
                            loading = true
                            errorMessage = null
                            when (val result = registerUseCase(RegisterUseCase.Params(email, username, password))) {
                                is AppResult.Success -> currentStep = AuthStep.Login
                                is AppResult.Failure -> errorMessage = result.error.toUiMessage()
                            }
                            loading = false
                        }
                    },
                    onBackToLogin = {
                        errorMessage = null
                        currentStep = AuthStep.Login
                    },
                )

                AuthStep.ForgotPassword -> ForgotPasswordScreen(
                    loading = loading,
                    errorMessage = errorMessage,
                    onSubmit = { email ->
                        scope.launch {
                            loading = true
                            errorMessage = null
                            when (val result = forgotPasswordUseCase(ForgotPasswordUseCase.Params(email))) {
                                is AppResult.Success -> currentStep = AuthStep.Login
                                is AppResult.Failure -> errorMessage = result.error.toUiMessage()
                            }
                            loading = false
                        }
                    },
                    onBackToLogin = {
                        errorMessage = null
                        currentStep = AuthStep.Login
                    },
                )

                AuthStep.Preferences -> PreferencesScreen(
                    loading = loading,
                    errorMessage = errorMessage,
                    loadPreferences = {
                        when (val result = getOnboardingPreferencesUseCase(Unit)) {
                            is AppResult.Success -> result.value
                            is AppResult.Failure -> OnboardingPreferences()
                        }
                    },
                    onSave = { preferences ->
                        scope.launch {
                            loading = true
                            errorMessage = null
                            when (val result = saveOnboardingPreferencesUseCase(preferences)) {
                                is AppResult.Success -> currentStep = AuthStep.Home
                                is AppResult.Failure -> errorMessage = result.error.toUiMessage()
                            }
                            loading = false
                        }
                    },
                )

                AuthStep.Home -> HomeStubScreen(
                    onSignOut = {
                        currentStep = AuthStep.Login
                        errorMessage = null
                    }
                )
            }
        }
    }
}

@Composable
private fun IntroScreen(
    onContinue: () -> Unit,
    onSignIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Every grower, individually vetted.", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Build your sanctuary with trusted aquatic plants and hardscape.")
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Continue")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
            Text("Sign in")
        }
    }
}

@Composable
private fun LoginScreen(
    loading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AuthScreenContainer(title = "Sign in") {
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onLogin(email.trim(), password) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Sign in")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onCreateAccount, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Create account")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onForgotPassword, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Forgot password")
        }
        AuthStatus(loading = loading, errorMessage = errorMessage)
    }
}

@Composable
private fun RegisterScreen(
    loading: Boolean,
    errorMessage: String?,
    onRegister: (String, String, String) -> Unit,
    onBackToLogin: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AuthScreenContainer(title = "Create account") {
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onRegister(username.trim(), email.trim(), password) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Register")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBackToLogin, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Back to login")
        }
        AuthStatus(loading = loading, errorMessage = errorMessage)
    }
}

@Composable
private fun ForgotPasswordScreen(
    loading: Boolean,
    errorMessage: String?,
    onSubmit: (String) -> Unit,
    onBackToLogin: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }

    AuthScreenContainer(title = "Forgot password") {
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onSubmit(email.trim()) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Send reset link")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBackToLogin, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Back to login")
        }
        AuthStatus(loading = loading, errorMessage = errorMessage)
    }
}

@Composable
private fun PreferencesScreen(
    loading: Boolean,
    errorMessage: String?,
    loadPreferences: suspend () -> OnboardingPreferences,
    onSave: (OnboardingPreferences) -> Unit,
) {
    var loaded by remember { mutableStateOf(false) }
    var stayInTheLoop by rememberSaveable { mutableStateOf(true) }
    var nearbyGrowers by rememberSaveable { mutableStateOf(true) }
    var recommendations by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (!loaded) {
            val prefs = loadPreferences()
            stayInTheLoop = prefs.stayInTheLoop
            nearbyGrowers = prefs.seeNearbyGrowers
            recommendations = prefs.personalRecommendations
            loaded = true
        }
    }

    AuthScreenContainer(title = "A few things to make Junglyst yours") {
        PreferenceToggleRow("Stay in the loop", stayInTheLoop) { stayInTheLoop = it }
        PreferenceToggleRow("See nearby growers", nearbyGrowers) { nearbyGrowers = it }
        PreferenceToggleRow("Personal recommendations", recommendations) { recommendations = it }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                onSave(
                    OnboardingPreferences(
                        stayInTheLoop = stayInTheLoop,
                        seeNearbyGrowers = nearbyGrowers,
                        personalRecommendations = recommendations,
                    )
                )
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Enter the sanctuary")
        }
        AuthStatus(loading = loading, errorMessage = errorMessage)
    }
}

@Composable
private fun HomeStubScreen(onSignOut: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Welcome to Junglyst", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Phase 3 onboarding/auth flow completed.")
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("Sign out")
        }
    }
}

@Composable
private fun AuthScreenContainer(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))
        content()
    }
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AuthStatus(
    loading: Boolean,
    errorMessage: String?,
) {
    if (loading) {
        Spacer(modifier = Modifier.height(12.dp))
        CircularProgressIndicator()
    }
    if (!errorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
    }
}

private fun AppError.toUiMessage(): String = when (this) {
    is AppError.Network -> message ?: "Network request failed"
    is AppError.Unauthorized -> message
    is AppError.Validation -> fieldErrors.values.flatten().firstOrNull() ?: "Please check your input"
    is AppError.Unknown -> cause ?: "Something went wrong"
}
