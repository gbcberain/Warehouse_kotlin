package gbc.sa.warehouse.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;


data class Item(

    @SerializedName("Maktx")
    @Expose
    var name: String? = null,

    @SerializedName("Matnr")
    @Expose
    var itemCode: String? = null,

    @SerializedName("Uom")
    @Expose
    var UOM: String? = null,

    @SerializedName("Quantity")
    @Expose
    var qty: String? = null,

    @SerializedName("Quantity_Lo")
    @Expose
    var qtyLeft: String? = null,

    @SerializedName("zloadnumber")
    @Expose
    var loadNumber: String? = null,

    @SerializedName("Zprinted")
    @Expose
    var printed: String? = null,

    @SerializedName("Zmessage")
    @Expose
    var zmessage: String? = null

) : Serializable