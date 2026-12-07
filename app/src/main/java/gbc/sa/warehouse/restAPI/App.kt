package gbc.sa.warehouse.restAPI

import gbc.sa.warehouse.BuildConfig

class App {

    companion object {

        // PRODUCTION URL
        val ENVIRONMENT = BuildConfig.ENVIRONMENT
        val BASE_URL = BuildConfig.BASE_URL
        val COMMON_URL = BuildConfig.COMMON_URL
        val CHARSET = BuildConfig.CHARSET

        // API Endpoints
        val LOGIN = "${COMMON_URL}${BuildConfig.LOGIN}"
        val LOAD_SET = "${COMMON_URL}${BuildConfig.LOAD_SET}"
        val POST_LOAD = "${COMMON_URL}${BuildConfig.POST_LOAD}"
        val ODOMETER_SET = "${COMMON_URL}${BuildConfig.ODOMETER_SET}"
        val LOAD_BUFFER_SET = "${COMMON_URL}${BuildConfig.LOAD_BUFFER_SET}"
        val FORKLIFT_USER_AUTH_SET = "${COMMON_URL}${BuildConfig.FORKLIFT_USER_AUTH_SET}"
        val FORKLIFT_POST_SET = "${COMMON_URL}${BuildConfig.FORKLIFT_POSP_SET}"

        // Parameters
        const val PARAMS_VKBUR = "Vkbur"
        const val PARAMS_ROUTE = "Route"
        const val PARAMS_DRIVER = "Zdriver"
        const val PARAMS_UNAME = "Uname"

        // Preferences Keys
        const val ALLROUTE = "all_route"
        const val ALLFORKLIFT = "all_forklift"
        const val IS_LOGIN = "is_login"
        const val USERNAME = "username"
        const val PASSWORD = "password"
        const val SALES_OFFICE = "sale_office"
        const val OFFICE_NAME = "office_name"
        const val TRUCK = "truck"
        const val STORAGE_LOCATION = "storage_location"
        const val PLANT = "plant"
        const val VAN_LOCATION = "van_location"
        const val LANGUAGE = "language"
        const val LANGUAGE_EN = "en"
        const val LANGUAGE_AR = "ar"

        // Role Constants
        const val USER_ROLE = "user_role"
        const val ROLE_SHOPKEEPER = "Shopkeeper"
        const val ROLE_FORKLIFT = "Forklift"

        // Printing
        const val REQUEST = "REQUEST"
        const val LOAD_SUMMARY_REQUEST = "LoadSummaryRequest"
    }
}
