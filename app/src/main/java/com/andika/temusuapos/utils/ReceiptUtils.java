package com.andika.temusuapos.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.andika.temusuapos.model.Transaction;
import com.andika.temusuapos.model.TransactionItem;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReceiptUtils {

    public static File generateReceiptPdf(Context context, Transaction transaction, List<TransactionItem> items) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(300, 600, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(12f);

        int y = 40;
        paint.setFakeBoldText(true);
        canvas.drawText("TEMU SUA COFFEE", 80, y, paint);
        y += 20;
        paint.setFakeBoldText(false);
        paint.setTextSize(10f);
        canvas.drawText("Jl. Coffee Shop No. 123", 80, y, paint);
        y += 30;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        canvas.drawText("Date: " + sdf.format(new Date(transaction.getTimestamp())), 20, y, paint);
        y += 15;
        canvas.drawText("Order ID: #TRX-" + transaction.getId(), 20, y, paint);
        y += 25;

        canvas.drawText("--------------------------------------------------", 20, y, paint);
        y += 20;

        for (TransactionItem item : items) {
            canvas.drawText(item.getProductName() + " x" + item.getQuantity(), 20, y, paint);
            String price = "Rp " + String.format("%,.0f", item.getPrice() * item.getQuantity());
            canvas.drawText(price, 220, y, paint);
            y += 20;
        }

        y += 10;
        canvas.drawText("--------------------------------------------------", 20, y, paint);
        y += 25;

        paint.setFakeBoldText(true);
        canvas.drawText("TOTAL", 20, y, paint);
        String totalStr = "Rp " + String.format("%,.0f", transaction.getTotal());
        canvas.drawText(totalStr, 220, y, paint);
        y += 30;

        paint.setFakeBoldText(false);
        paint.setTextSize(8f);
        paint.setColor(Color.GRAY);
        canvas.drawText("Developed by Andika", 100, 580, paint);

        document.finishPage(page);

        File pdfFile = new File(context.getExternalFilesDir(null), "Receipt_" + transaction.getId() + ".pdf");
        try {
            document.writeTo(new FileOutputStream(pdfFile));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            document.close();
        }
        return pdfFile;
    }

    public static void shareReceipt(Context context, File pdfFile) {
        if (pdfFile == null) return;
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", pdfFile);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Share Receipt"));
    }
}
