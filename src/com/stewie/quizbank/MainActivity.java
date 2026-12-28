package com.stewie.quizbank;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.util.Base64;
import org.json.JSONObject;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.widget.FrameLayout;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.graphics.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import org.json.JSONObject;
public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_REQ = 1001;
    private static final int DOC_REQ = 1002;
    private boolean pageReady = false;
    private java.util.List<Uri> pendingUris = new java.util.ArrayList<>();
    private java.util.List<String> pendingLinks = new java.util.ArrayList<>();
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.setBackgroundColor(Color.WHITE);
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        // Keep the whole WebView (including the fixed bottom nav 首页/刷题/导入/我的)
        // above the system gesture/navigation bar on edge-to-edge devices.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), 0,
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(root);
        root.requestApplyInsets();
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        // 关闭双指缩放
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String url) { pageReady = true; handleIncoming(getIntent());
                if (!pendingUris.isEmpty()) { java.util.List<Uri> q = new java.util.ArrayList<>(pendingUris); pendingUris.clear(); deliverUris(q); }
                if (!pendingLinks.isEmpty()) { java.util.List<String> q = new java.util.ArrayList<>(pendingLinks); pendingLinks.clear(); for (String l : q) deliverLink(l); } }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                    FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
"application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-powerpoint",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/pdf", "text/plain", "text/markdown", "text/csv",
                    "text/tab-separated-values", "text/html", "application/xhtml+xml",
                    "application/rtf", "text/rtf", "text/xml", "application/xml",
                    "application/vnd.oasis.opendocument.text",
                    "application/vnd.oasis.opendocument.spreadsheet",
                    "application/vnd.oasis.opendocument.presentation",
                    "application/epub+zip", "application/zip",
                    "application/json", "application/octet-stream"});
                try { startActivityForResult(intent, FILE_REQ); }
                catch (Exception e) { fileCallback = null; return false; }
                return true;
            }
        });
        if (saved != null) web.restoreState(saved);
        else web.loadUrl("file:///android_asset/index.html");
    }
    public class Bridge {


        @JavascriptInterface public void pickDocuments(String source) {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
"application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-powerpoint",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/pdf", "text/plain", "text/markdown", "text/csv",
                    "text/tab-separated-values", "text/html", "application/xhtml+xml",
                    "application/rtf", "text/rtf", "text/xml", "application/xml",
                    "application/vnd.oasis.opendocument.text",
                    "application/vnd.oasis.opendocument.spreadsheet",
                    "application/vnd.oasis.opendocument.presentation",
                    "application/epub+zip", "application/zip",
                    "application/json", "application/octet-stream"});
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                // Prefer system DocumentsUI so MIUI does not route to media "安全访问" picker
                String[] pkgs = {"com.android.documentsui", "com.google.android.documentsui"};
                for (String pkg : pkgs) {
                    Intent direct = new Intent(intent); direct.setPackage(pkg);
                    if (getPackageManager().resolveActivity(direct, PackageManager.MATCH_DEFAULT_ONLY) != null) {
                        try { startActivityForResult(direct, DOC_REQ); return; } catch (Exception ignored) {}
                    }
                }
                try { startActivityForResult(intent, DOC_REQ); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "打不开文档选择器", Toast.LENGTH_LONG).show(); }
            });
        }
        @JavascriptInterface public void openChatApp(String app) {
            runOnUiThread(() -> {
                String pkg = "QQ".equals(app) ? "com.tencent.mobileqq" : "com.tencent.mm";
                Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
                if (launch == null) { Toast.makeText(MainActivity.this, "没找到" + app, Toast.LENGTH_LONG).show(); return; }
                try { startActivity(launch);
                    Toast.makeText(MainActivity.this, "在对话里点开题库文件，右上角…→用其他应用打开/分享→选「刷」导入", Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(MainActivity.this, "打不开" + app, Toast.LENGTH_LONG).show(); }
            });
        }

        private String brandKey() {
            String s = ((Build.MANUFACTURER == null ? "" : Build.MANUFACTURER) + " "
                    + (Build.BRAND == null ? "" : Build.BRAND)).toLowerCase();
            if (s.contains("xiaomi") || s.contains("redmi") || s.contains("poco")) return "xiaomi";
            if (s.contains("huawei")) return "huawei";
            if (s.contains("honor")) return "honor";
            if (s.contains("oppo") || s.contains("realme") || s.contains("oneplus")) return "oppo";
            if (s.contains("vivo") || s.contains("iqoo")) return "vivo";
            if (s.contains("samsung")) return "samsung";
            if (s.contains("meizu")) return "meizu";
            if (s.contains("google") || s.contains("pixel")) return "google";
            return "generic";
        }
        private String brandDisplay(String key) {
            switch (key) {
                case "xiaomi": return "小米/红米";
                case "huawei": return "华为";
                case "honor": return "荣耀";
                case "oppo": return "OPPO/一加/真我";
                case "vivo": return "vivo/iQOO";
                case "samsung": return "三星";
                case "meizu": return "魅族";
                case "google": return "Google Pixel";
                default: return Build.MANUFACTURER == null ? "本机" : Build.MANUFACTURER;
            }
        }
        private String aiDisplay(String key) {
            switch (key) {
                case "xiaomi": return "小爱同学";
                case "huawei": return "小艺";
                case "honor": return "YOYO";
                case "oppo": return "小布助手";
                case "vivo": return "蓝心小V";
                case "samsung": return "Bixby";
                case "meizu": return "Aicy";
                case "google": return "Gemini";
                default: return "自带AI";
            }
        }
        @JavascriptInterface public String getDeviceAi() {
            String key = brandKey();
            return key + "|" + brandDisplay(key) + "|" + aiDisplay(key);
        }

        @JavascriptInterface public void askDoubao(String text) { askExternalAi(text, "com.larus.nova", "豆包"); }
        @JavascriptInterface public void askDeepSeek(String text) { askExternalAi(text, "com.deepseek.chat", "DeepSeek"); }
        private void askExternalAi(String text, String pkg, String name) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("问" + name, text));
                PackageManager pm = getPackageManager();
                boolean installed = true;
                try { pm.getPackageInfo(pkg, 0); } catch (Exception e) { installed = false; }
                if (installed) {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain"); send.setPackage(pkg);
                    send.putExtra(Intent.EXTRA_SUBJECT, "帮我讲这道题");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    if (tryStart(pm, send)) {
                        Toast.makeText(MainActivity.this, "已把题目发给" + name, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent proc = new Intent(Intent.ACTION_PROCESS_TEXT);
                    proc.setType("text/plain"); proc.setPackage(pkg);
                    proc.putExtra(Intent.EXTRA_PROCESS_TEXT, text);
                    proc.putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true);
                    if (tryStart(pm, proc)) return;
                    Intent launch = pm.getLaunchIntentForPackage(pkg);
                    if (launch != null) {
                        try { startActivity(launch);
                            Toast.makeText(MainActivity.this, "题目已复制，在" + name + "里长按粘贴发送", Toast.LENGTH_LONG).show();
                            return;
                        } catch (Exception ignored) {}
                    }
                }
                Toast.makeText(MainActivity.this, "还没装" + name + "，题目已复制，先去应用商店装" + name, Toast.LENGTH_LONG).show();
                try {
                    Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg));
                    startActivity(market);
                } catch (Exception ignored) {}
            });
        }
        @JavascriptInterface public void askXiaoAi(String text) { askSystemAi(text); }
        @JavascriptInterface public void askSystemAi(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("问自带AI", text));
                PackageManager pm = getPackageManager();
                // 各品牌自带AI：小米小爱/华为小艺/荣耀YOYO/OPPO小布/vivo小V/三星Bixby/魅族Aicy等
                String[][] ais = {
                    {"com.miui.voiceassist", "小爱同学", "xiaomi"},
                    {"com.huawei.vassistant", "小艺", "huawei"},
                    {"com.hihonor.vassistant", "YOYO", "honor"},
                    {"com.coloros.assistantscreen", "小布助手", "oppo"},
                    {"com.coloros.breeno", "小布助手", "oppo"},
                    {"com.oppo.assistant", "小布助手", "oppo"},
                    {"com.oneplus.assistant", "小布助手", "oppo"},
                    {"com.vivo.assistant", "蓝心小V", "vivo"},
                    {"com.vivo.agent", "蓝心小V", "vivo"},
                    {"com.samsung.android.bixby.agent", "Bixby", "samsung"},
                    {"com.meizu.voiceassistant", "Aicy", "meizu"},
                    {"com.google.android.apps.bard", "Gemini", "google"},
                    {"com.google.android.googlequicksearchbox", "Gemini", "google"},
                };
                // 按本机品牌优先：先试本品牌自带AI，再试其他已装AI
                final String myKey = brandKey();
                java.util.Arrays.sort(ais, (a, b) -> Boolean.compare(!a[2].equals(myKey), !b[2].equals(myKey)));
                for (String[] ai : ais) {
                    String pkg = ai[0];
                    try { pm.getPackageInfo(pkg, 0); } catch (Exception e) { continue; }
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain"); send.setPackage(pkg);
                    send.putExtra(Intent.EXTRA_SUBJECT, "帮我讲这道题");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    if (tryStart(pm, send)) {
                        Toast.makeText(MainActivity.this, "已把题目发给" + ai[1], Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent proc = new Intent(Intent.ACTION_PROCESS_TEXT);
                    proc.setType("text/plain"); proc.setPackage(pkg);
                    proc.putExtra(Intent.EXTRA_PROCESS_TEXT, text);
                    proc.putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true);
                    if (tryStart(pm, proc)) return;
                    Intent assist = new Intent(Intent.ACTION_ASSIST);
                    assist.setPackage(pkg);
                    assist.putExtra(Intent.EXTRA_TEXT, text);
                    if (tryStart(pm, assist)) {
                        Toast.makeText(MainActivity.this, "题目已复制，在" + ai[1] + "里长按粘贴发送", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Intent launch = pm.getLaunchIntentForPackage(pkg);
                    if (launch != null) {
                        try { startActivity(launch);
                            Toast.makeText(MainActivity.this, "题目已复制，在" + ai[1] + "里长按粘贴发送", Toast.LENGTH_LONG).show();
                            return;
                        } catch (Exception ignored) {}
                    }
                }
                // 通用：系统默认助手（任何品牌）
                Intent assist = new Intent(Intent.ACTION_ASSIST);
                assist.putExtra(Intent.EXTRA_TEXT, text);
                if (tryStart(pm, assist)) {
                    Toast.makeText(MainActivity.this, "题目已复制，在自带AI里长按粘贴发送", Toast.LENGTH_LONG).show();
                    return;
                }
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_SUBJECT, "帮我讲这道题");
                share.putExtra(Intent.EXTRA_TEXT, text);
                try { startActivity(Intent.createChooser(share, "发给自带AI解析")); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "没找到自带AI，题目已复制", Toast.LENGTH_LONG).show(); }
            });
        }
        private boolean tryStart(PackageManager pm, Intent intent) {
            ResolveInfo ri = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri == null) return false;
            try { startActivity(intent); return true; }
            catch (Exception e) { return false; }
        }

        @JavascriptInterface public void shareBank(String data, String filename) {
            runOnUiThread(() -> {
                try {
                    String safe = filename == null ? "刷题库分享.shua.json"
                        : filename.replaceAll("[\\\\/:*?\"<>|]", "_");
                    if (!safe.endsWith(".json")) safe += ".json";
                    File dir = new File(getCacheDir(), "shared");
                    if (!dir.exists()) dir.mkdirs();
                    File f = new File(dir, safe);
                    try (FileOutputStream out = new FileOutputStream(f)) {
                        out.write(data.getBytes(StandardCharsets.UTF_8));
                    }
                    Uri uri = Uri.parse("content://com.stewie.quizbank.share/shared/" + Uri.encode(safe));
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("application/json");
                    send.putExtra(Intent.EXTRA_STREAM, uri);
                    send.putExtra(Intent.EXTRA_SUBJECT, "分享题库：" + safe);
                    send.putExtra(Intent.EXTRA_TITLE, safe);
                    send.putExtra(Intent.EXTRA_TEXT, "这是「刷」题库分享文件。装好「刷」后，在「导入」里选择这个文件即可获得题库；在微信/QQ里也可以点开文件，选「用其他应用打开→刷」直接导入。");
                    send.setClipData(ClipData.newUri(getContentResolver(), safe, uri));
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    Intent chooser = Intent.createChooser(send, "分享题库给朋友");
                    chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(chooser);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "分享失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("刷题库分享链接", text));
                Toast.makeText(MainActivity.this, "链接已复制", Toast.LENGTH_SHORT).show();
            });
        }
        @JavascriptInterface public String pasteText() {
            try {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence t = cm.getPrimaryClip().getItemAt(0).coerceToText(MainActivity.this);
                    return t == null ? "" : t.toString();
                }
            } catch (Exception ignored) {}
            return "";
        }
        @JavascriptInterface public void shareText(String text, String title) {
            runOnUiThread(() -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, title);
                send.putExtra(Intent.EXTRA_TEXT, text);
                try { startActivity(Intent.createChooser(send, title)); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "分享失败：" + e.getMessage(), Toast.LENGTH_LONG).show(); }
            });
        }
        @JavascriptInterface public void fetchUrl(String url) {
            new Thread(() -> {
                try {
                    String current = url;
                    byte[] data = null; String name = "链接题库.json";
                    for (int hop = 0; hop < 6; hop++) {
                        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(current).openConnection();
                        conn.setConnectTimeout(15000); conn.setReadTimeout(30000);
                        conn.setInstanceFollowRedirects(false);
                        conn.setRequestProperty("User-Agent", "ShuaQuiz/3.6 Android");
                        int code = conn.getResponseCode();
                        if (code >= 300 && code < 400 && conn.getHeaderField("Location") != null) {
                            current = new java.net.URL(new java.net.URL(current), conn.getHeaderField("Location")).toString();
                            conn.disconnect(); continue;
                        }
                        if (code < 200 || code >= 300) throw new Exception("链接下载失败（HTTP " + code + "）");
                        String path = new java.net.URL(current).getPath();
                        String last = path.substring(path.lastIndexOf('/') + 1);
                        if (!last.isEmpty()) name = java.net.URLDecoder.decode(last, "UTF-8");
                        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                        try (InputStream in = conn.getInputStream()) {
                            byte[] buf = new byte[8192]; int n;
                            while ((n = in.read(buf)) > 0) {
                                bos.write(buf, 0, n);
                                if (bos.size() > 20 * 1024 * 1024) throw new Exception("链接文件太大（超过20MB）");
                            }
                        }
                        data = bos.toByteArray(); conn.disconnect(); break;
                    }
                    if (data == null) throw new Exception("链接跳转太多次，下载失败");
                    String b64 = Base64.encodeToString(data, Base64.NO_WRAP);
                    String js = "window.onFetchResult && onFetchResult(true,"
                        + JSONObject.quote(name) + "," + JSONObject.quote(b64) + ")";
                    runOnUiThread(() -> web.evaluateJavascript(js, null));
                } catch (Exception e) {
                    String js = "window.onFetchResult && onFetchResult(false,"
                        + JSONObject.quote("链接下载失败：" + e.getMessage()) + ",\"\")";
                    runOnUiThread(() -> web.evaluateJavascript(js, null));
                }
            }).start();
        }
        @JavascriptInterface public void saveBackup(String data) {
            runOnUiThread(() -> {
                try {
                    if (Build.VERSION.SDK_INT >= 29) {
                        ContentValues v = new ContentValues();
                        v.put(MediaStore.Downloads.DISPLAY_NAME, "刷题库备份.json");
                        v.put(MediaStore.Downloads.MIME_TYPE, "application/json");
                        v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                        Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                            out.write(data.getBytes(StandardCharsets.UTF_8));
                        }
                    } else {
                        File f = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "刷题库备份.json");
                        try (FileOutputStream out = new FileOutputStream(f)) {
                            out.write(data.getBytes(StandardCharsets.UTF_8));
                        }
                    }
                    Toast.makeText(MainActivity.this, "备份已保存到 Download 文件夹", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "保存失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent); setIntent(intent); handleIncoming(intent);
    }
    private void handleIncoming(Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_SEND.equals(action) && !Intent.ACTION_SEND_MULTIPLE.equals(action)
                && !Intent.ACTION_VIEW.equals(action)) return;
        // shua://import#d=... 分享链接直接导入
        if (Intent.ACTION_VIEW.equals(action) && intent.getData() != null
                && "shua".equals(intent.getData().getScheme())) {
            String link = intent.getDataString();
            intent.setAction(null);
            deliverLink(link);
            return;
        }
        // 从微信/QQ等分享过来的链接文字
        if (Intent.ACTION_SEND.equals(action)) {
            CharSequence shared = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (shared != null) {
                String link = extractShareLink(shared.toString());
                if (link != null) {
                    intent.setAction(null);
                    deliverLink(link);
                    return;
                }
            }
        }
        java.util.List<Uri> uris = new java.util.ArrayList<>();
        if (Intent.ACTION_VIEW.equals(action) && intent.getData() != null) uris.add(intent.getData());
        Object stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (stream instanceof Uri) uris.add((Uri) stream);
        java.util.ArrayList<Uri> multi = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
        if (multi != null) uris.addAll(multi);
        if (intent.getClipData() != null) {
            for (int i = 0; i < intent.getClipData().getItemCount(); i++) {
                Uri u = intent.getClipData().getItemAt(i).getUri();
                if (u != null && !uris.contains(u)) uris.add(u);
            }
        }
        if (uris.isEmpty()) return;
        intent.setAction(null); // 防重复导入
        deliverUris(uris);
    }
    private String extractShareLink(String text) {
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("shua://import[^\\s\"'<>]+", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) return m.group();
        m = java.util.regex.Pattern
            .compile("https?://[^\\s\"'<>]+", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) return m.group();
        return null;
    }
    private void deliverLink(String link) {
        if (link == null || link.isEmpty()) return;
        if (!pageReady) { pendingLinks.add(link); return; }
        String js = "window.importShareLink && importShareLink(" + JSONObject.quote(link) + ")";
        runOnUiThread(() -> web.evaluateJavascript(js, null));
    }
    private void deliverUris(java.util.List<Uri> uris) {
        if (!pageReady) { pendingUris.addAll(uris); return; }
        new Thread(() -> {
            for (Uri uri : uris) {
                try {
                    String name = "题库.txt";
                    try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
                        if (c != null && c.moveToFirst()) {
                            int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            if (idx >= 0 && c.getString(idx) != null) name = c.getString(idx);
                        }
                    }
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    try (InputStream in = getContentResolver().openInputStream(uri)) {
                        byte[] buf = new byte[8192]; int n;
                        while ((n = in.read(buf)) > 0) {
                            bos.write(buf, 0, n);
                            if (bos.size() > 20 * 1024 * 1024) throw new Exception("文件太大（超过20MB）");
                        }
                    }
                    String b64 = Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
                    String js = "window.importSharedFile && importSharedFile("
                        + JSONObject.quote(name) + "," + JSONObject.quote(b64) + ")";
                    runOnUiThread(() -> web.evaluateJavascript(js, null));
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "导入失败：" + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }
        }).start();
    }
    @Override protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req, result, data);
        if (req == DOC_REQ) {
            if (result == RESULT_OK && data != null) {
                java.util.List<Uri> uris = new java.util.ArrayList<>();
                if (data.getClipData() != null) {
                    for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                        Uri u = data.getClipData().getItemAt(i).getUri();
                        if (u != null) { try { getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {} uris.add(u); }
                    }
                } else if (data.getData() != null) {
                    Uri u = data.getData();
                    try { getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {}
                    uris.add(u);
                }
                if (!uris.isEmpty()) deliverUris(uris);
            }
            return;
        }
        if (req == FILE_REQ && fileCallback != null) {
            Uri[] uris = null;
            if (result == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int n = data.getClipData().getItemCount();
                    uris = new Uri[n];
                    for (int i = 0; i < n; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    uris = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }
    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
