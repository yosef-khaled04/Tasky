package com.example.tasky;

import android.content.Context;
import android.graphics.Color;

public class StatusUtils {
    public static String toDisplay(Context context, String status) {
        if (status == null) return "";
        switch (status) {
            case "Pending":     return context.getString(R.string.status_pending);
            case "In Progress": return context.getString(R.string.status_in_progress);
            case "Completed":   return context.getString(R.string.status_completed);
            default:            return status;
        }
    }

    // لون لكل حالة
    public static int toColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "Pending":     return Color.parseColor("#E65100"); // برتقالي
            case "In Progress": return Color.parseColor("#1565C0"); // أزرق
            case "Completed":   return Color.parseColor("#2E7D32"); // أخضر
            default:            return Color.GRAY;
        }
    }
}