package gbc.sa.warehouse.utils;

import org.json.JSONArray;
import org.json.JSONException;
import java.math.BigDecimal;

/** Receipt-only stock columns and exact decimal totals; does not alter SAP posting. */
public final class StockPrintTable {
    private StockPrintTable() { }

    public static JSONArray headers() {
        return new JSONArray().put("Material").put("Description").put("Old Stock")
                .put("New Stock").put("Total Stock").put("To Load").put("UOM");
    }

    public static JSONArray row(String material, String description, String oldStock,
                               String newStock, String toLoad, String uom) {
        BigDecimal total = quantity(oldStock).add(quantity(newStock));
        return new JSONArray().put(material).put(description).put(oldStock).put(newStock)
                .put(format(total)).put(toLoad).put(uom);
    }

    static JSONArray totals(JSONArray rows) throws JSONException {
        BigDecimal oldStock = BigDecimal.ZERO, newStock = BigDecimal.ZERO, toLoad = BigDecimal.ZERO;
        for (int i = 0; i < rows.length(); i++) {
            JSONArray row = rows.getJSONArray(i);
            oldStock = oldStock.add(quantity(row.optString(2)));
            newStock = newStock.add(quantity(row.optString(3)));
            toLoad = toLoad.add(quantity(row.optString(5)));
        }
        return new JSONArray().put("").put("Total").put(format(oldStock)).put(format(newStock))
                .put(format(oldStock.add(newStock))).put(format(toLoad)).put("");
    }

    private static BigDecimal quantity(String value) {
        if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(value.trim());
    }

    private static String format(BigDecimal value) {
        return value.setScale(Math.max(3, value.scale())).toPlainString();
    }
}
