package com.junglyst.customer.navigation

sealed interface AppRoute {
    val path: String
}

sealed interface AuthRoute : AppRoute {
    data object Intro : AuthRoute { override val path: String = "auth/intro" }
    data object Login : AuthRoute { override val path: String = "auth/login" }
    data object Register : AuthRoute { override val path: String = "auth/register" }
    data object ForgotPassword : AuthRoute { override val path: String = "auth/forgot-password" }
}

sealed interface MainRoute : AppRoute {
    data object Home : MainRoute { override val path: String = "main/home" }
    data object Shop : MainRoute { override val path: String = "main/shop" }
    data object Cart : MainRoute { override val path: String = "main/cart" }
    data object Orders : MainRoute { override val path: String = "main/orders" }
    data object Profile : MainRoute { override val path: String = "main/profile" }
}
