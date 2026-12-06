package com.example.tasky;

import android.content.Context;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageStorage {

    // بينسخ الصورة لمجلد خاص بالتطبيق، وبيرجّع مسار النسخة (أو null لو فشل)
    public static String copyToInternal(Context context, Uri uri) {
        File dir = new File(context.getFilesDir(), "task_images");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "task_" + System.currentTimeMillis() + ".jpg");

        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(out)) {
            if (in == null) return null;
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                os.write(buffer, 0, n);
            }
            return out.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}