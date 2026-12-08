package gbc.sa.warehouse.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Bounded receipt strips preserve Android's Arabic shaping on both printers. */
final class LoadReceiptRenderer {
    static List<Bitmap> render(JSONObject data, int width) throws Exception {
        List<Bitmap> strips = new ArrayList<>();
        add(strips, "LOADING SHEET", width, 32, true);
        if ("yes".equalsIgnoreCase(data.optString("IsRePrint")))
            add(strips, "(Reprint Copy)", width, 24, true);
        String[][] fields = {{"Loading Date", "Date"}, {"Loading Time", "Time"},
                {"Loading Number", "Load Number"}, {"Printed By", "User"},
                {"Plant", "Plant"}, {"Storage Location", "Location"},
                {"Sales Office", "SalesOffice"}, {"Sales Office Name", "officeName"},
                {"Driver Name", "Driver Name"}, {"Driver Code", "Driver Code"},
                {"Truck Number", "Truck"}, {"Van Location", "Van"}};
        headerDetails(strips, fields, data, width);
        add(strips, "LOADING DETAILS", width, 28, true);
        JSONArray headers = data.getJSONArray("HEADERS");
        JSONArray rows = data.getJSONArray("data");
        tableRow(strips, headers, width, true);
        for (int i = 0; i < rows.length(); i++) {
            tableRow(strips, rows.getJSONArray(i), width, false);
        }
        tableRow(strips, StockPrintTable.totals(rows), width, true);
        signatures(strips, width);
        return strips;
    }

    private static void headerDetails(List<Bitmap> strips, String[][] fields, JSONObject data, int width) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(24);
        int gap = 32;
        int columnWidth = (width - 32 - gap) / 2;
        for (int i = 0; i < fields.length; i++) {
            String left = fields[i][0] + ": " + data.optString(fields[i][1]);
            StaticLayout leftLayout = detailLayout(left, paint, columnWidth);
            if (i + 1 < fields.length && leftLayout.getLineCount() == 1) {
                String right = fields[i + 1][0] + ": " + data.optString(fields[i + 1][1]);
                StaticLayout rightLayout = detailLayout(right, paint, columnWidth);
                if (rightLayout.getLineCount() == 1) {
                    int height = Math.max(leftLayout.getHeight(), rightLayout.getHeight()) + 24;
                    Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
                    Canvas canvas = new Canvas(bitmap);
                    canvas.drawColor(Color.WHITE);
                    canvas.save();
                    canvas.translate(16, 8);
                    leftLayout.draw(canvas);
                    canvas.restore();
                    canvas.save();
                    canvas.translate(16 + columnWidth + gap, 8);
                    rightLayout.draw(canvas);
                    canvas.restore();
                    strips.add(bitmap);
                    i++;
                    continue;
                }
            }
            // Preserve field order and give long values the full printable width.
            // Values exceeding even that width wrap rather than being truncated.
            add(strips, left, width, 24, false);
        }
    }

    private static StaticLayout detailLayout(String text, TextPaint paint, int width) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(true).build();
    }

    private static void signatures(List<Bitmap> strips, int width) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(24);
        String[] labels = {"\n____________________\nSTORE KEEPER\n",
                "\n____________________\nDUTY SUPERVISOR\n"};
        int columnWidth = (width - 32) / 2;
        StaticLayout[] layouts = new StaticLayout[labels.length];
        int height = 0;
        for (int i = 0; i < labels.length; i++) {
            layouts[i] = StaticLayout.Builder.obtain(labels[i], 0, labels[i].length(), paint, columnWidth - 16)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(true).build();
            height = Math.max(height, layouts[i].getHeight());
        }
        String salesmanText = "\n________________________\nSALESMAN\n";
        StaticLayout salesman = StaticLayout.Builder.obtain(salesmanText, 0, salesmanText.length(), paint, width - 32)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(true).build();
        // Keep the two-column row and Salesman together in one footer image.
        int salesmanTop = height + 24;
        Bitmap bitmap = Bitmap.createBitmap(width, salesmanTop + salesman.getHeight() + 24, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        for (int i = 0; i < layouts.length; i++) {
            canvas.save();
            canvas.translate(24 + i * columnWidth, 8);
            layouts[i].draw(canvas);
            canvas.restore();
        }
        canvas.save();
        canvas.translate(16, salesmanTop);
        salesman.draw(canvas);
        canvas.restore();
        strips.add(bitmap);
    }

    private static void tableRow(List<Bitmap> strips, JSONArray cells, int width, boolean header) {
        // Material | Description | Old Stock | New Stock | Total Stock | To Load | UOM
        int[] widths = {116, 224, 100, 100, 100, 100, 60};
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(22);
        paint.setFakeBoldText(header);
        List<StaticLayout> layouts = new ArrayList<>();
        int height = 0;
        for (int i = 0; i < widths.length; i++) {
            String value = cells.optString(i).trim();
            StaticLayout layout = StaticLayout.Builder.obtain(value, 0, value.length(), paint, widths[i] - 10)
                    .setIncludePad(true).build();
            layouts.add(layout);
            height = Math.max(height, layout.getHeight());
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height + 20, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        int x = 16;
        for (int i = 0; i < layouts.size(); i++) {
            canvas.save();
            canvas.translate(x, 8);
            layouts.get(i).draw(canvas);
            canvas.restore();
            x += widths[i];
        }
        canvas.drawLine(16, height + 16, width - 16, height + 16, paint);
        strips.add(bitmap);
    }

    private static void add(List<Bitmap> strips, String text, int width, int size, boolean center) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(size);
        StaticLayout layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width - 32)
                .setAlignment(center ? Layout.Alignment.ALIGN_CENTER : Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(true).build();
        Bitmap bitmap = Bitmap.createBitmap(width, layout.getHeight() + 24, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        canvas.translate(16, 8);
        layout.draw(canvas);
        strips.add(bitmap);
    }
}
