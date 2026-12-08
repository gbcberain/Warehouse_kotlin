package gbc.sa.warehouse.utils;

import android.graphics.Bitmap;
import java.io.IOException;
import zicox.zpSDK.zpBluetoothPrinter;

/** Bounds the SDK's quadratic image-to-hex conversion without changing receipt pixels. */
final class UrovoBitmapPrinter {
    private UrovoBitmapPrinter() { }
    interface Cancellation { boolean isCancelled(); }

    static void print(zpBluetoothPrinter printer, Bitmap source, Cancellation cancelled) throws IOException {
        // Smaller existing SDK pages avoid the long pause on the large signature image.
        // Consecutive pages contain exactly the original rows, with no added feed/padding.
        for (int top = 0; top < source.getHeight(); top += 96) {
            if (cancelled.isCancelled()) throw new IOException("Printing cancelled");
            int height = Math.min(96, source.getHeight() - top);
            Bitmap image = Bitmap.createBitmap(source.getWidth(), height, Bitmap.Config.ARGB_8888);
            try {
                // SDK DrawBitmap requires one 32-bit color per pixel. getPixels also
                // avoids depending on the source bitmap's RGB_565 storage format.
                int[] pixels = new int[source.getWidth() * height];
                source.getPixels(pixels, 0, source.getWidth(), 0, top, source.getWidth(), height);
                image.setPixels(pixels, 0, source.getWidth(), 0, 0, source.getWidth(), height);
                printer.pageSetup(image.getWidth(), image.getHeight());
                printer.alignLeft();
                printer.drawGraphic(0, 0, image.getWidth(), image.getHeight(), image);
                if (!printer.print(0, 0)) throw new IOException("Urovo rejected print data");
            } finally { image.recycle(); }
        }
    }
}
