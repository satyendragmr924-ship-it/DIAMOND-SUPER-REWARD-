package com.example.ui.navigation

enum class AppRoute(val routeName: String, val isTopLevel: Boolean = false) {
    HOME("home", isTopLevel = true),
    SUPER_OFFERS("super_offers", isTopLevel = true),
    MEGA_OFFERS("mega_offers"),
    PUBG_SKILL_ZONE("pubg_skill_zone", isTopLevel = true),
    DAILY_CHECK_IN("daily_check_in"),
    TIME_WALL("time_wall"),
    WALLET("wallet", isTopLevel = true),
    REDEEM_CENTER("redeem_center"),
    REFERRAL("referral"),
    PROFILE("profile", isTopLevel = true),
    ADMIN_PANEL("admin_panel")
}
