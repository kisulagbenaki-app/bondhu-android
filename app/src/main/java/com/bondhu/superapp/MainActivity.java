
package com.bondhu.superapp;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebResourceResponse;
import android.webkit.PermissionRequest;
import android.graphics.Color;

public class MainActivity extends Activity {

    private WebView webView;

    private static final int NOTIFICATION_PERMISSION_CODE = 1201;
    private static final int MICROPHONE_PERMISSION_CODE = 1202;

    private PermissionRequest pendingPermissionRequest;

    private static final String APP_URL =
            "https://winter-shadow-4d0e.pocketwalletapp49.workers.dev/";

    private static final String APP_HOST =
            "winter-shadow-4d0e.pocketwalletapp49.workers.dev";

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

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(final PermissionRequest request) {

                runOnUiThread(() -> {

                    if (!isTrustedOrigin(request)) {
                        request.deny();
                        return;
                    }

                    boolean audioRequested = false;

                    for (String resource : request.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                            audioRequested = true;
                            break;
                        }
                    }

                    if (!audioRequested) {
                        request.deny();
                        return;
                    }

                    if (Build.VERSION.SDK_INT >= 23 &&
                            checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                                    != PackageManager.PERMISSION_GRANTED) {

                        if (pendingPermissionRequest != null) {
                            pendingPermissionRequest.deny();
                        }

                        pendingPermissionRequest = request;

                        requestPermissions(
                                new String[]{Manifest.permission.RECORD_AUDIO},
                                MICROPHONE_PERMISSION_CODE
                        );

                    } else {
                        grantMicrophone(request);
                    }
                });
            }

            @Override
            public void onPermissionRequestCanceled(PermissionRequest request) {
                if (pendingPermissionRequest == request) {
                    pendingPermissionRequest = null;
                }
            }
        });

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

        if (savedInstanceState != null) {
            WebBackForwardList restoredList =
                    webView.restoreState(savedInstanceState);

            if (restoredList == null) {
                webView.loadUrl(APP_URL);
            }
        } else {
            webView.loadUrl(APP_URL);
        }

        requestNotificationPermission();
    }

    private boolean isTrustedOrigin(PermissionRequest request) {

        Uri origin = request.getOrigin();

        return origin != null
                && "https".equalsIgnoreCase(origin.getScheme())
                && APP_HOST.equalsIgnoreCase(origin.getHost());
    }

    private void grantMicrophone(PermissionRequest request) {

        if (!isTrustedOrigin(request)) {
            request.deny();
            return;
        }

        request.grant(new String[]{
                PermissionRequest.RESOURCE_AUDIO_CAPTURE
        });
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

        if (requestCode == MICROPHONE_PERMISSION_CODE) {

            if (pendingPermissionRequest != null) {

                PermissionRequest request = pendingPermissionRequest;
                pendingPermissionRequest = null;

                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    grantMicrophone(request);

                } else {
                    request.deny();
                }
            }
        }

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

        if (pendingPermissionRequest != null) {
            pendingPermissionRequest.deny();
            pendingPermissionRequest = null;
        }

        if (webView != null) {
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
