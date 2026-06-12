package com.andika.temusuapos.utils;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class PrinterHelper {
    private static final String TAG = "PrinterHelper";
    private static final UUID PRINTER_UUID = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");

    @SuppressLint("MissingPermission")
    public static void printReceipt(Context context, Transaction transaction, List<TransactionItem> items) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(context, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Toast.makeText(context, "Please enable Bluetooth", Toast.LENGTH_SHORT).show();
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        BluetoothDevice foundDevice = null;
        for (BluetoothDevice device : pairedDevices) {
            // Usually POS printers have "POS", "Printer", or similar in name
            String deviceName = device.getName();
            if (deviceName != null && (deviceName.toLowerCase().contains("pos") || deviceName.toLowerCase().contains("printer"))) {
                foundDevice = device;
                break;
            }
        }

        final BluetoothDevice finalPrinterDevice = foundDevice;
        if (finalPrinterDevice == null) {
            Toast.makeText(context, "No paired printer found", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try (BluetoothSocket socket = finalPrinterDevice.createRfcommSocketToServiceRecord(PRINTER_UUID)) {
                socket.connect();
                OutputStream outputStream = socket.getOutputStream();

                // ESC/POS Commands (Basic)
                byte[] center = new byte[]{0x1B, 0x61, 0x01};
                byte[] left = new byte[]{0x1B, 0x61, 0x00};
                byte[] boldOn = new byte[]{0x1B, 0x45, 0x01};
                byte[] boldOff = new byte[]{0x1B, 0x45, 0x00};

                outputStream.write(center);
                outputStream.write(boldOn);
                outputStream.write("TEMU SUA COFFEE\n".getBytes());
                outputStream.write(boldOff);
                outputStream.write("Temu tak sekadar tatap, tapi rasa yang menetap\n\n".getBytes());
                
                outputStream.write(left);
                outputStream.write(("Trx ID: " + transaction.getId() + "\n").getBytes());
                outputStream.write(("Date: " + new java.util.Date() + "\n").getBytes());
                outputStream.write("--------------------------------\n".getBytes());

                for (TransactionItem item : items) {
                    String line = String.format(Locale.getDefault(), "%-20s %2d x %s\n", 
                            item.getProductName(), item.getQuantity(), String.format(Locale.getDefault(), "%,.0f", item.getPrice()));
                    outputStream.write(line.getBytes());
                }

                outputStream.write("--------------------------------\n".getBytes());
                outputStream.write(String.format(Locale.getDefault(), "Subtotal: %s\n", String.format(Locale.getDefault(), "%,.0f", transaction.getSubtotal())).getBytes());
                outputStream.write(String.format(Locale.getDefault(), "Discount: %s\n", String.format(Locale.getDefault(), "%,.0f", transaction.getDiscount())).getBytes());
                outputStream.write(String.format(Locale.getDefault(), "Tax:      %s\n", String.format(Locale.getDefault(), "%,.0f", transaction.getTax())).getBytes());
                outputStream.write(boldOn);
                outputStream.write(String.format(Locale.getDefault(), "TOTAL:    Rp %,.0f\n", transaction.getTotal()).getBytes());
                outputStream.write(boldOff);
                outputStream.write("--------------------------------\n".getBytes());
                outputStream.write(center);
                outputStream.write(("Payment: " + transaction.getPaymentMethod() + "\n\n").getBytes());
                outputStream.write("Thank You!\n".getBytes());
                outputStream.write("Follow us @temusuacoffee\n\n\n\n".getBytes());

                outputStream.flush();
                Thread.sleep(500); // Wait for data to be sent
            } catch (IOException | InterruptedException e) {
                Log.e(TAG, "Error printing receipt", e);
            }
        }).start();
    }
}