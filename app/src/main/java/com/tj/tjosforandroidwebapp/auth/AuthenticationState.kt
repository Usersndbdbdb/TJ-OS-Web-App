package com.tj.tjosforandroidwebapp.auth

sealed class AuthenticationState {
    object Unauthenticated : AuthenticationState()
    object Authenticating : AuthenticationState()
    data class Authenticated(val username: String? = null) : AuthenticationState()
}
