package com.hippo.ehviewer.download;

import androidx.core.app.NotificationCompat;
import androidx.core.graphics.drawable.IconCompat;

/** Java helper for AndroidX Live Updates ProgressStyle fluent Java setters. */
public final class DownloadLiveUpdate {
    private DownloadLiveUpdate() {}

    public static NotificationCompat.ProgressStyle progressStyle(
            boolean styledByProgress,
            boolean indeterminate,
            int progress,
            IconCompat trackerIcon) {
        NotificationCompat.ProgressStyle style = new NotificationCompat.ProgressStyle();
        style.setStyledByProgress(styledByProgress);
        style.setProgressIndeterminate(indeterminate);
        style.setProgress(progress);
        if (trackerIcon != null && !indeterminate) {
            style.setProgressTrackerIcon(trackerIcon);
        }
        return style;
    }
}
