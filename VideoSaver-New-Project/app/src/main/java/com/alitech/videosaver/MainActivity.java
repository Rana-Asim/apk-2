package com.alitech.videosaver;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.net.URL;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText linkInput;
    private TextView status;
    private Button downloadButton;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF17152B);
        getWindow().setNavigationBarColor(0xFF17152B);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(30), dp(22), dp(22));
        page.setBackgroundColor(0xFFF7F6FC);

        TextView brand = new TextView(this);
        brand.setText("▶  VideoSaver");
        brand.setTextSize(27);
        brand.setTextColor(0xFF211B43);
        brand.setTypeface(null, 1);
        page.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("Save videos from links you are allowed to download");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF68647A);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(8);
        page.addView(subtitle, subParams);

        TextView heading = new TextView(this);
        heading.setText("Paste video link");
        heading.setTextSize(18);
        heading.setTextColor(0xFF211B43);
        heading.setTypeface(null, 1);
        LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(-1, -2);
        hParams.topMargin = dp(34);
        page.addView(heading, hParams);

        linkInput = new EditText(this);
        linkInput.setSingleLine(false);
        linkInput.setMinLines(2);
        linkInput.setMaxLines(3);
        linkInput.setHint("https://example.com/video.mp4");
        linkInput.setTextSize(15);
        linkInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        linkInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        linkInput.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(12);
        page.addView(linkInput, inputParams);

        downloadButton = new Button(this);
        downloadButton.setText("Download video");
        downloadButton.setTextColor(0xFFFFFFFF);
        downloadButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF7257FF));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, dp(54));
        btnParams.topMargin = dp(16);
        page.addView(downloadButton, btnParams);
        downloadButton.setOnClickListener(v -> startDownload());

        status = new TextView(this);
        status.setText("Downloads are saved to your phone's Downloads folder.");
        status.setTextSize(13);
        status.setTextColor(0xFF68647A);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(18);
        page.addView(status, statusParams);

        TextView note = new TextView(this);
        note.setText("\nSupported now: direct downloadable video file URLs.\\n\nYouTube, Instagram, Facebook and TikTok share links are recognized as platform links, but this starter version does not extract videos from those services. Use each platform's official download/save option where available. Do not download content without permission.");
        note.setTextSize(13);
        note.setTextColor(0xFF555166);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(24);
        page.addView(note, noteParams);

        setContentView(page);
    }

    private void startDownload() {
        String raw = linkInput.getText().toString().trim();
        if (raw.isEmpty()) { status.setText("Please paste a link first."); return; }

        Uri uri;
        try {
            uri = Uri.parse(raw);
            String scheme = uri.getScheme();
            if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) || uri.getHost() == null)
                throw new IllegalArgumentException();
        } catch (Exception e) {
            status.setText("This link is not valid. Paste a complete https:// link.");
            return;
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (isPlatformHost(host)) {
            status.setText("This is a social-platform share link. This version cannot extract it. Open the platform and use its official download option if available.");
            return;
        }

        String path = uri.getLastPathSegment();
        if (path == null || !path.toLowerCase(Locale.ROOT).matches(".*\\.(mp4|m4v|mov|webm|3gp|mkv)$")) {
            status.setText("This URL does not look like a direct video file. A webpage link alone is not enough in this version.");
            return;
        }

        try {
            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle(path);
            request.setDescription("Downloading with VideoSaver");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, path);
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(false);
            DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            manager.enqueue(request);
            status.setText("Download started. Check your notification and Downloads folder.");
        } catch (Exception e) {
            status.setText("Could not start download. Check the link and try again.");
        }
    }

    private boolean isPlatformHost(String host) {
        return host.contains("youtube.com") || host.equals("youtu.be") ||
               host.contains("instagram.com") || host.contains("facebook.com") ||
               host.equals("fb.watch") || host.contains("tiktok.com") ||
               host.contains("twitter.com") || host.equals("x.com") ||
               host.contains("pinterest.");
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
