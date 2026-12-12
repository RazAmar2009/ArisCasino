package com.example.ariscasino

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseHelper {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun isLoggedIn(): Boolean = auth.currentUser != null

    // Creates the account in Firebase Auth, then saves the profile in Firestore.
    // onResult gets null on success, or an error message.
    fun signUp(
        name: String,
        username: String,
        email: String,
        password: String,
        onResult: (String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid
                val user = hashMapOf(
                    "name" to name,
                    "username" to username,
                    "email" to email,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid).set(user)
                    .addOnSuccessListener { onResult(null) }
                    .addOnFailureListener { onResult(it.message ?: "Could not save profile") }
            }
            .addOnFailureListener { onResult(it.message ?: "Sign up failed") }
    }

    fun logIn(email: String, password: String, onResult: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(it.message ?: "Log in failed") }
    }

    // Reads the logged-in user's name from Firestore
    fun loadName(onResult: (String) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc -> onResult(doc.getString("name") ?: "") }
    }

    fun logOut() = auth.signOut()
}