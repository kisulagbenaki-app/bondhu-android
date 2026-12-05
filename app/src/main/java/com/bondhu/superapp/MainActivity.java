package com.bondhu.superapp;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebResourceResponse;
import android.graphics.Color;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {

    private WebView webView;

    private static final int NOTIFICATION_PERMISSION_CODE = 1201;

    private static final String APP_URL =
            "https://winter-shadow-4d0e.pocketwalletapp49.workers.dev/";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(3, 25, 78));
        getWindow().setNavigationBarColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setSupportZoom(false);

        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {
                return false;
            }

            @Override
            public void onReceivedError(
                    WebView view,
                    WebResourceRequest request,
                    WebResourceError error) {

                super.onReceivedError(view, request, error);

                if (request.isForMainFrame()) {
                    showOfflinePage();
                }
            }

            @Override
            public void onReceivedHttpError(
                    WebView view,
                    WebResourceRequest request,
                    WebResourceResponse response) {

                super.onReceivedHttpError(view, request, response);

                if (request.isForMainFrame()
                        && response.getStatusCode() >= 400) {
                    showOfflinePage();
                }
            }
        });

        setContentView(webView);

        // Replaced !webView.restoreState(savedInstanceState) with WebBackForwardList null check
        if (savedInstanceState != null) {
            WebBackForwardList restoredList = webView.restoreState(savedInstanceState);
            if (restoredList == null) {
                webView.loadUrl(APP_URL);
            }
        } else {
            webView.loadUrl(APP_URL);
        }

        requestNotificationPermission();
    }

    private void showOfflinePage() {

        String html =
                "<!DOCTYPE html>" +
                "<html lang='bn'>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1'>" +
                "<title>বন্ধু</title>" +
                "<style>" +
                "body{font-family:sans-serif;background:#edf3f7;" +
                "display:flex;align-items:center;justify-content:center;" +
                "min-height:90vh;text-align:center;margin:0;color:#17324d;}" +
                ".box{padding:25px;}" +
                "button{background:#03194e;color:white;border:0;" +
                "padding:14px 28px;border-radius:10px;font-size:16px;}" +
                "</style></head>" +
                "<body><div class='box'>" +
                "<h2>ইন্টারনেট সংযোগ পাওয়া যাচ্ছে না</h2>" +
                "<p>বন্ধু অ্যাপ ব্যবহার করতে ইন্টারনেট চালু করুন।</p>" +
                "<button onclick=\"window.location.href='" + APP_URL + "'\">" +
                "আবার চেষ্টা করুন</button>" +
                "</div></body></html>";

        webView.loadDataWithBaseURL(
                APP_URL,
                html,
                "text/html",
                "UTF-8",
                null
        );
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            // Firebase notification integration will be added later.
        }
    }

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
