package gbc.sa.warehouse.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class RouteModel(

    @SerializedName("Name1")
    @Expose
    var name: String? = null,

    @SerializedName("Lzone")
    @Expose
    var route: String? = null,

    @SerializedName("Kunnr")
    @Expose
    var zone: String? = null,

    @SerializedName("balance")
    @Expose
    var balance: String? = null,

    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("Chasis")
    @Expose
    var chasis: String? = null,

    @SerializedName("salesofficename")
    @Expose
    var salesOfficeName: String? = null,

    @SerializedName("Vkbur")
    @Expose
    var salesOffice: String? = null,

    @SerializedName("Storagelocation")
    @Expose
    var storageLocation: String? = null,

    @SerializedName("StoragelocationD")
    @Expose
    var storageLocationD: String? = null,

    @SerializedName("Plant")
    @Expose
    var plant: String? = null,

    @SerializedName("PlantDescr")
    @Expose
    var plantName: String? = null,

    @SerializedName("Truck")
    @Expose
    var truck: String? = null,

    @SerializedName("vanlocation")
    @Expose
    var vanLocation: String? = null

) : Serializable


//class RouteModel(
//    val salesmanId: String,       // e.g. "EMP-00142"
//    val salesmanName: String,     // e.g. "Ahmed Al-Rashidi"
//    val routeCode: String,        // e.g. "RT-NORTH-04"
//    val routeArea: String,        // e.g. "Northern District"
//    val stopCount: Int,           // e.g. 18
//    val totalOrders: Int,         // e.g. 142
//    val creditLimit: String,      // e.g. "SAR 50K"
//    val avatarLabel: String,      // initials, e.g. "AR"
//    val avatarColorType: AvatarColor
//) {
//    enum class AvatarColor { TEAL, PURPLE, ORANGE }
//}