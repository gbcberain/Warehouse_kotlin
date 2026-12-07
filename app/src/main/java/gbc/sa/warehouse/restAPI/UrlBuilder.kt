package gbc.sa.warehouse.restAPI

import android.text.TextUtils
import java.io.UnsupportedEncodingException
import java.net.URLEncoder

object UrlBuilder {
    @JvmOverloads
    fun build(
        collection: String?,
        parameters: HashMap<String?, String?>?,
        filters: HashMap<String?, String?>?,
        isOr: Boolean = false
    ): String? {
        var url = collection

        if (parameters != null && parameters.size > 0) {
            url += paramsBuilder(parameters)
        }

        if (filters != null && filters.size > 0) {
            url += "?sap-client=786&" + filtersBuilder(filters, isOr)
        }

        return url
    }

    fun buildOData(collection: String?, field: String, value: String?): String {
        val cleanVal = clean(value)
        return "$collection?\$filter=$field%20eq%20'$cleanVal'&\$format=json"
    }

    fun paramsBuilder(hashMap: HashMap<String?, String?>): String {
        val list = ArrayList<String?>()

        for (entry in hashMap.entries) {
            var value = if (entry.value == null) null else entry.value.toString()

            value = clean(value)

            try {
                value =
                    URLEncoder.encode(value, App.CHARSET).replace("+", "%20").replace("%3A", ":")
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            }

            list.add(entry.key.toString() + "='" + value + "'")
        }

        return "(" + TextUtils.join(",", list) + ")"
    }

    fun filtersBuilder(hashMap: HashMap<String?, String?>, isOr: Boolean): String {
        val list = ArrayList<String?>()

        for (entry in hashMap.entries) {
            var value = if (entry.value == null) null else entry.value.toString()

            value = clean(value)

            try {
                value =
                    URLEncoder.encode(value, App.CHARSET).replace("+", "%20").replace("%3A", ":")
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            }

            list.add(entry.key.toString() + "%20eq%20'" + value + "'")
        }

        return "\$filter=" + TextUtils.join("%20" + (if (isOr) "or" else "and") + "%20", list)
    }

    fun clean(data: String?): String {
        var data = data
        if (data == null) return ""

        data = data.replace("([^A-Za-z0-9&: \\-\\.,_\\?\\*]*)".toRegex(), "")

        data = data.replace("([ ]+)".toRegex(), " ")
        return data
    }
}