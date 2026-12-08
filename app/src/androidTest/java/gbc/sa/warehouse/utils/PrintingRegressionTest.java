package gbc.sa.warehouse.utils;

import android.graphics.Bitmap;
import android.graphics.Color;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.util.List;
import zicox.zpSDK.zpBluetoothPrinter;
import static org.junit.Assert.*;

public class PrintingRegressionTest {
    @Test public void matchesOnlySelectedPrinterFamily() {
        assertTrue(LoadPrinterController.matchesPrinter("Bixolon", "SPP-R410"));
        assertTrue(LoadPrinterController.matchesPrinter("Bixolon", "SPP-R1410"));
        assertTrue(LoadPrinterController.matchesPrinter("Bixolon", " spp-r410 "));
        assertTrue(LoadPrinterController.matchesPrinter("Urovo", "K419_5424"));
        assertFalse(LoadPrinterController.matchesPrinter("Bixolon", "K419_5424"));
        assertFalse(LoadPrinterController.matchesPrinter("Urovo", "SPP-R410"));
        assertFalse(LoadPrinterController.matchesPrinter("Urovo", "K419_5424L"));
        assertFalse(LoadPrinterController.matchesPrinter("Urovo", null));
    }

    @Test public void sumsDecimalStocksWithoutRoundingErrors() throws Exception {
        JSONArray rows = new JSONArray()
                .put(StockPrintTable.row("A", "Water", "106.000", "50.000", "50.000", "CAR"))
                .put(StockPrintTable.row("B", "Water", "0.100", "0.200", "0.200", "CAR"));
        assertEquals("0.300", rows.getJSONArray(1).getString(4));
        JSONArray totals = StockPrintTable.totals(rows);
        assertEquals("Total", totals.getString(1));
        assertEquals("106.100", totals.getString(2));
        assertEquals("50.200", totals.getString(3));
        assertEquals("156.300", totals.getString(4));
        assertEquals("50.200", totals.getString(5));
        assertEquals("", totals.getString(6));
        assertEquals("0.000", StockPrintTable.totals(new JSONArray()).getString(4));
        assertEquals("UOM", StockPrintTable.headers().getString(6));
    }

    @Test public void repeatedUrovoFooterKeepsEveryPixel() throws Exception {
        JSONObject data = new JSONObject().put("HEADERS", StockPrintTable.headers())
                .put("data", new JSONArray());
        List<Bitmap> strips = LoadReceiptRenderer.render(data, 832);
        try {
            Bitmap footer = strips.get(strips.size() - 1);
            CapturePrinter printer = new CapturePrinter(footer);
            for (int job = 0; job < 2; job++) {
                printer.rows = 0;
                UrovoBitmapPrinter.print(printer, footer, () -> false);
                assertEquals(footer.getHeight(), printer.rows);
            }
            int ink = 0;
            for (int y = footer.getHeight() / 2; y < footer.getHeight(); y++)
                for (int x = 0; x < footer.getWidth(); x++)
                    if (footer.getPixel(x, y) != Color.WHITE) ink++;
            assertTrue("Salesman region must not be blank", ink > 0);
        } finally {
            for (Bitmap strip : strips) strip.recycle();
        }
    }

    /** Uses SDK page composition but never connects to Bluetooth or prints paper. */
    private static final class CapturePrinter extends zpBluetoothPrinter {
        private final Bitmap source;
        private int rows;
        CapturePrinter(Bitmap source) {
            super(InstrumentationRegistry.getInstrumentation().getTargetContext());
            this.source = source;
        }
        @Override public void drawGraphic(int x, int y, int width, int height, Bitmap image) {
            assertTrue(height <= 96);
            assertEquals(Bitmap.Config.ARGB_8888, image.getConfig());
            for (int yy = 0; yy < height; yy++) for (int xx = 0; xx < width; xx++)
                assertEquals(source.getPixel(xx, rows + yy), image.getPixel(xx, yy));
            super.drawGraphic(x, y, width, height, image);
            rows += height;
        }
        @Override public boolean print(int first, int second) {
            noPrint(first, second);
            assertTrue(getprintPrintStr().contains("PRINT"));
            return true;
        }
    }
}
