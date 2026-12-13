package gbc.sa.warehouse.utils;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import gbc.sa.warehouse.R;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import zicox.zpSDK.zpBluetoothPrinter;

/** Native Warehouse print flow. Does not depend on React Native or SFA business models. */
public final class LoadPrinterController {
    public static final int PERMISSIONS = 7401, ENABLE = 7402;
    public interface PermissionRequests {
        void requestPermissions(String[] permissions);
        void enableBluetooth();
    }
    private final PermissionRequests permissionRequests;
    private final Activity activity;
    private final Runnable success;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final BluetoothAdapter bluetooth = BluetoothAdapter.getDefaultAdapter();
    private ProgressDialog progress;
    private JSONObject receipt;
    private String type;
    private int copyCount = PrintCopies.MIN;
    private AlertDialog selectionDialog;
    private boolean registered, busy, searching;
    private volatile boolean closed;
    private BluetoothDevice pendingBond;
    private volatile BluetoothSocket socket;
    private volatile zpBluetoothPrinter urovo;
    private String urovoAddress;

    public LoadPrinterController(Activity activity, Runnable success, PermissionRequests permissionRequests) {
        this.permissionRequests = permissionRequests;
        this.activity = activity;
        this.success = success;
    }

    public void start(JSONArray payload) {
        if (busy || closed) return;
        try {
            receipt = payload.getJSONArray(0).getJSONObject(0).getJSONObject("mainArr");
            receipt.getJSONArray("HEADERS");
            receipt.getJSONArray("data");
        } catch (Exception error) { error("Load summary data is unavailable."); return; }
        busy = true;
        type = null;
        copyCount = PrintCopies.MIN;
        PrintCopies copies = new PrintCopies();
        View content = activity.getLayoutInflater().inflate(R.layout.dialog_printer_selection, null);
        RadioGroup printers = content.findViewById(R.id.printer_type_group);
        Button minus = content.findViewById(R.id.printer_copy_minus);
        Button plus = content.findViewById(R.id.printer_copy_plus);
        TextView count = content.findViewById(R.id.printer_copy_count);
        Runnable updateCounter = () -> {
            count.setText(String.valueOf(copies.get()));
            minus.setEnabled(copies.get() > PrintCopies.MIN);
            plus.setEnabled(copies.get() < PrintCopies.MAX);
        };
        minus.setOnClickListener(view -> { copies.decrease(); updateCounter.run(); });
        plus.setOnClickListener(view -> { copies.increase(); updateCounter.run(); });
        updateCounter.run();
        selectionDialog = new AlertDialog.Builder(activity).setTitle(R.string.printer_selection_title)
                .setView(content)
                .setPositiveButton(R.string.print, null)
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> cancel())
                .setOnCancelListener(dialog -> cancel()).create();
        selectionDialog.show();
        Button print = selectionDialog.getButton(AlertDialog.BUTTON_POSITIVE);
        print.setEnabled(false);
        printers.setOnCheckedChangeListener((group, checked) -> print.setEnabled(
                checked == R.id.printer_bixolon || checked == R.id.printer_urovo));
        print.setOnClickListener(view -> {
            if (closed || !print.isEnabled()) return;
            print.setEnabled(false);
            type = printers.getCheckedRadioButtonId() == R.id.printer_bixolon ? "Bixolon" : "Urovo";
            copyCount = copies.get();
            selectionDialog.dismiss();
            selectionDialog = null;
            prepare();
        });
    }

    private String[] permissions() {
        return Build.VERSION.SDK_INT >= 31
                ? new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT}
                : new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private void prepare() {
        if (closed) return;
        if (bluetooth == null) { error("Bluetooth is not available on this device."); return; }
        for (String permission : permissions()) {
            if (activity.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                permissionRequests.requestPermissions(permissions());
                return;
            }
        }
        if (!bluetooth.isEnabled()) {
            permissionRequests.enableBluetooth();
            return;
        }
        findPrinter();
    }

    public void onPermissionsResult(int request) {
        if (request != PERMISSIONS || closed) return;
        for (String permission : permissions()) {
            if (activity.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                error("Nearby device/Bluetooth permission is required to find and connect to a printer.");
                return;
            }
        }
        prepare();
    }

    public void onBluetoothResult(int request) {
        if (request != ENABLE || closed) return;
        if (bluetooth.isEnabled()) prepare();
        else error("Enable Bluetooth to print.");
    }

    private void findPrinter() {
        try {
            registerPrinterReceiver();
            progress = new ProgressDialog(activity);
            progress.setTitle(type);
            progress.setMessage("Finding " + type + " printer…");
            progress.setIndeterminate(true);
            progress.setCancelable(false);
            progress.setButton(ProgressDialog.BUTTON_NEGATIVE, "Cancel", (dialog, which) -> cancel());
            progress.show();
            List<BluetoothDevice> paired = new ArrayList<>(bluetooth.getBondedDevices());
            // A deterministic choice when several printers of the selected type are paired.
            Collections.sort(paired, Comparator.comparing(BluetoothDevice::getAddress));
            for (BluetoothDevice device : paired) {
                if (matchesPrinter(type, device.getName())) {
                    select(device);
                    return;
                }
            }
            searching = true;
            bluetooth.cancelDiscovery();
            if (!bluetooth.startDiscovery()) {
                error("Unable to scan for " + type + ". Check Bluetooth and Location settings, then retry.");
                return;
            }
            handler.postDelayed(searchTimeout, 25000);
        } catch (Exception failure) {
            error("Unable to find " + type + " printer: " + failure.getMessage());
        }
    }

    static boolean matchesPrinter(String type, String name) {
        if (name == null) return false;
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        // Match the SFA name families, including SPP-R410/SPP-R1410 and K419_5424.
        // SFA excludes the devices whose names end in L.
        if (normalized.endsWith("L")) return false;
        return "Bixolon".equals(type) ? normalized.startsWith("SPP")
                : "Urovo".equals(type) && normalized.startsWith("K419");
    }

    private final Runnable searchTimeout = () -> {
        if (searching) error("No " + type + " printer found ("
                + ("Bixolon".equals(type) ? "SPP…" : "K419…")
                + "). Turn on the printer, enable its Bluetooth and try printing again.");
    };

    private void registerPrinterReceiver() {
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        if (!registered) {
            if (Build.VERSION.SDK_INT >= 33) activity.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            else activity.registerReceiver(receiver, filter);
            registered = true;
        }
    }

    private void select(BluetoothDevice device) {
        if (closed || !busy) return;
        searching = false;
        handler.removeCallbacks(searchTimeout);
        bluetooth.cancelDiscovery();
        if (progress != null) {
            progress.setMessage("Connecting to " + device.getName() + "…");
            progress.getButton(ProgressDialog.BUTTON_NEGATIVE).setVisibility(android.view.View.GONE);
        }
        if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
            pendingBond = device;
            if (!device.createBond()) { error("Could not start pairing. Pair the printer in Bluetooth settings and retry."); return; }
            handler.postDelayed(bondTimeout, 60000);
        } else print(device);
    }

    private final Runnable bondTimeout = () -> {
        if (pendingBond != null) { pendingBond = null; error("Pairing timed out. Please try again."); }
    };

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (closed || !busy) return;
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (searching && BluetoothDevice.ACTION_FOUND.equals(intent.getAction()) && device != null) {
                try {
                    if (matchesPrinter(type, device.getName())) select(device);
                } catch (Exception failure) {
                    error("Unable to connect to " + type + ": " + failure.getMessage());
                }
            }
            if (BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(intent.getAction())
                    && pendingBond != null && pendingBond.equals(device)) {
                int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE);
                if (state == BluetoothDevice.BOND_BONDED) {
                    handler.removeCallbacks(bondTimeout);
                    pendingBond = null;
                    print(device);
                } else if (state == BluetoothDevice.BOND_NONE) {
                    pendingBond = null;
                    error("Printer pairing was cancelled or failed.");
                }
            }
        }
    };

    private void print(BluetoothDevice device) {
        final String jobType = type;
        final JSONObject jobReceipt = receipt;
        final int jobCopies = copyCount;
        worker.execute(() -> {
            List<Bitmap> strips = null;
            boolean completed = false;
            String failureMessage = null;
            int[] sentCopies = {0};
            try {
                if (closed) throw new IOException("Printing cancelled");
                // Both reference devices (SPP-R410 and K419) use four-inch, 832-dot paper.
                strips = LoadReceiptRenderer.render(jobReceipt, 832);
                if ("Urovo".equals(jobType)) {
                    // Reuse the live SDK connection for consecutive jobs. Opening
                    // a new SDK instance overwrites its static socket/stream fields.
                    if (urovo == null || !device.getAddress().equals(urovoAddress)) {
                        disconnect();
                        urovo = new zpBluetoothPrinter(activity.getApplicationContext());
                        if (!urovo.connect(device.getAddress())) throw new IOException("Urovo connection failed");
                        urovoAddress = device.getAddress();
                    }
                    final List<Bitmap> pages = strips;
                    PrintCopies.send(jobCopies, number -> {
                        showCopyProgress(number, jobCopies);
                        for (Bitmap strip : pages) UrovoBitmapPrinter.print(urovo, strip, () -> closed);
                        if (closed) throw new IOException("Printing cancelled");
                        sentCopies[0]++;
                    });
                } else {
                    disconnect();
                    socket = device.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"));
                    final BluetoothSocket connecting = socket;
                    Runnable timeout = () -> { try { connecting.close(); } catch (IOException ignored) { } };
                    handler.postDelayed(timeout, 20000);
                    try { socket.connect(); } finally { handler.removeCallbacks(timeout); }
                    OutputStream output = socket.getOutputStream();
                    final List<Bitmap> pages = strips;
                    PrintCopies.send(jobCopies, number -> {
                        if (closed) throw new IOException("Printing cancelled");
                        showCopyProgress(number, jobCopies);
                        output.write(new byte[]{27, 64});
                        for (Bitmap strip : pages) raster(output, strip);
                        // Feed after every complete receipt, including its signatures.
                        output.write(new byte[]{27, 74, (byte) 192});
                        output.flush();
                        if (closed) throw new IOException("Printing cancelled");
                        sentCopies[0]++;
                    });
                }
                if (closed) throw new IOException("Printing cancelled");
                completed = true;
            } catch (Exception failure) {
                failureMessage = activity.getString(R.string.printer_copy_error,
                        sentCopies[0], jobCopies, failure.getMessage());
            } finally {
                // Both printers may still be consuming their receive buffers.
                // Urovo retains the same connection across jobs; Bixolon retains
                // its existing behavior of reconnecting at the start of the next.
                if (!completed || closed) disconnect();
                if (strips != null) for (Bitmap strip : strips) strip.recycle();
            }
            // Do not enable another job before all worker cleanup is finished.
            final String resultError = failureMessage;
            handler.post(() -> {
                if (closed) return;
                if (resultError != null) { error(resultError); return; }
                dismissProgress();
                busy = false;
                success.run();
            });
        });
    }

    private void showCopyProgress(int number, int total) {
        handler.post(() -> {
            if (!closed && progress != null)
                progress.setMessage(activity.getString(R.string.printer_copy_progress, number, total));
        });
    }

    private void raster(OutputStream output, Bitmap bitmap) throws IOException {
        // Restore the original multi-row image commands that produced clear text.
        // The successful socket is kept open separately to protect the footer.
        int bytes = (bitmap.getWidth() + 7) / 8;
        for (int top = 0; top < bitmap.getHeight(); top += 24) {
            if (closed) throw new IOException("Printing cancelled");
            int height = Math.min(24, bitmap.getHeight() - top);
            byte[] band = new byte[8 + bytes * height];
            band[0] = 29; band[1] = 118; band[2] = 48;
            band[4] = (byte) bytes; band[5] = (byte) (bytes >> 8);
            band[6] = (byte) height; band[7] = (byte) (height >> 8);
            for (int y = 0; y < height; y++) for (int x = 0; x < bitmap.getWidth(); x++) {
                int pixel = bitmap.getPixel(x, top + y);
                int grey = ((pixel >> 16 & 255) * 30 + (pixel >> 8 & 255) * 59 + (pixel & 255) * 11) / 100;
                if (grey < 160) band[8 + y * bytes + x / 8] |= (byte) (128 >> (x % 8));
            }
            output.write(band);
        }
        output.flush();
    }

    private void dismissProgress() { if (progress != null) { progress.dismiss(); progress = null; } }
    private void error(String message) {
        if (closed) return;
        cancel();
        new AlertDialog.Builder(activity).setTitle("Printer").setMessage(message)
                .setPositiveButton("OK", null).show();
    }
    private void cancel() {
        busy = false;
        if (selectionDialog != null) { selectionDialog.dismiss(); selectionDialog = null; }
        searching = false;
        handler.removeCallbacks(searchTimeout);
        pendingBond = null;
        handler.removeCallbacks(bondTimeout);
        try { if (bluetooth != null) bluetooth.cancelDiscovery(); } catch (SecurityException ignored) { }
        dismissProgress();
    }
    private void disconnect() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
        socket = null;
        try { if (urovo != null) urovo.disconnect(); } catch (Exception ignored) { }
        urovo = null;
        urovoAddress = null;
    }
    public void close() {
        closed = true;
        cancel();
        disconnect();
        if (registered) { activity.unregisterReceiver(receiver); registered = false; }
        worker.shutdownNow();
    }
}
