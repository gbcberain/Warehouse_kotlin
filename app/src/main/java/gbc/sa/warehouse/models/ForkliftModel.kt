package gbc.sa.warehouse.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ForkliftModel(

    @SerializedName("Lgort")
    @Expose
    var lgort: String? = null,

    @SerializedName("Uname")
    @Expose
    var uname: String? = null,

    @SerializedName("EquipmentNumber")
    @Expose
    var equipmentNumber: String? = null,

    @SerializedName("LicensePlate")
    @Expose
    var licensePlate: String? = null,

    @SerializedName("Chasis")
    @Expose
    var chasis: String? = null,

    @SerializedName("Message")
    @Expose
    var message: String? = null,

    @SerializedName("Zhours")
    @Expose
    var zHours: String? = null

) : Serializable
