package com.example.tasky;

import android.content.Context;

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
}