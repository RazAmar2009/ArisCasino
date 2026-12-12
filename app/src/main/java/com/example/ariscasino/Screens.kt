package com.example.ariscasino

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ButtonShape = RoundedCornerShape(12.dp)

// ---------- Shared pieces ----------

// "——— ♠ ———" over "Ari's Casino"
@Composable
fun CasinoHeader(titleSize: TextUnit = 36.sp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.width(70.dp), thickness = 2.dp, color = Color.Black)
            Text(
                text = "\u2660\uFE0E", // ♠ shown as text, not emoji
                fontSize = titleSize * 0.8f,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(Modifier.width(70.dp), thickness = 2.dp, color = Color.Black)
        }
        Text(
            text = "Ari’s Casino",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            color = Color.Black
        )
    }
}

@Composable
fun BlackButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !loading,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White,
            disabledContainerColor = Color.DarkGray
        ),
        modifier = modifier.height(52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun WhiteButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = ButtonShape,
        border = BorderStroke(1.5.dp, Color.Black),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
        modifier = modifier.height(52.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun CasinoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val isPassword = keyboardType == KeyboardType.Password
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color.LightGray,
            cursorColor = Color.Black
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// Header + title + form fields, centered and scrollable when the keyboard is open
@Composable
fun FormScreen(title: String, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CasinoHeader(titleSize = 32.sp)
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

// ---------- Screens ----------

@Composable
fun WelcomeScreen(onSignUp: () -> Unit, onLogIn: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CasinoHeader(titleSize = 40.sp)
        Spacer(Modifier.height(24.dp))
        Image(
            painter = painterResource(R.drawable.casino_table),
            contentDescription = "Casino table",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BlackButton("Sign Up", onSignUp, Modifier.weight(1f))
            WhiteButton("Log In", onLogIn, Modifier.weight(1f))
        }
    }
}

@Composable
fun SignUpScreen(onSignedUp: () -> Unit, onGoToLogIn: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    FormScreen(title = "Sign Up") {
        CasinoTextField(name, { name = it }, "Name")
        CasinoTextField(username, { username = it }, "Username")
        CasinoTextField(email, { email = it }, "Email", KeyboardType.Email)
        CasinoTextField(password, { password = it }, "Password", KeyboardType.Password)

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp) }

        BlackButton(
            text = "Sign Up",
            loading = loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                when {
                    name.isBlank() || username.isBlank() || email.isBlank() || password.isBlank() ->
                        error = "Please fill in all fields"
                    password.length < 6 ->
                        error = "Password must be at least 6 characters"
                    else -> {
                        error = null
                        loading = true
                        FirebaseHelper.signUp(name.trim(), username.trim(), email.trim(), password) { err ->
                            loading = false
                            if (err == null) onSignedUp() else error = err
                        }
                    }
                }
            }
        )
        TextButton(onClick = onGoToLogIn) {
            Text("Already have an account? Log In", color = Color.Black)
        }
    }
}

@Composable
fun LogInScreen(onLoggedIn: () -> Unit, onGoToSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    FormScreen(title = "Log In") {
        CasinoTextField(email, { email = it }, "Email", KeyboardType.Email)
        CasinoTextField(password, { password = it }, "Password", KeyboardType.Password)

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp) }

        BlackButton(
            text = "Log In",
            loading = loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = "Please enter your email and password"
                } else {
                    error = null
                    loading = true
                    FirebaseHelper.logIn(email.trim(), password) { err ->
                        loading = false
                        if (err == null) onLoggedIn() else error = err
                    }
                }
            }
        )
        TextButton(onClick = onGoToSignUp) {
            Text("Don't have an account? Sign Up", color = Color.Black)
        }
    }
}

// Temporary home screen so you can see that login worked
@Composable
fun HomeScreen(onLogOut: () -> Unit) {
    var name by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { FirebaseHelper.loadName { name = it } }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CasinoHeader(titleSize = 36.sp)
        Spacer(Modifier.height(32.dp))
        Text(
            text = if (name.isEmpty()) "Welcome!" else "Welcome, $name!",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Spacer(Modifier.height(32.dp))
        WhiteButton("Log Out", onLogOut, Modifier.fillMaxWidth())
    }
}