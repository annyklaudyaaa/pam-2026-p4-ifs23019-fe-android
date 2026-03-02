package org.delcom.pam_p4_ifs23019.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        // Core Routes
        Home(path = "home"),
        Profile(path = "profile"),

        // Delcom Plants Routes
        Plants(path = "plants"),
        PlantsAdd(path = "plants/add"),
        PlantsDetail(path = "plants/{plantId}"),
        PlantsEdit(path = "plants/{plantId}/edit"),

        // Delcom Desserts Routes (Added)
        Desserts(path = "desserts"),
        DessertsAdd(path = "desserts/add"),
        DessertsDetail(path = "desserts/{dessertId}"),
        DessertsEdit(path = "desserts/{dessertId}/edit")
    }
}