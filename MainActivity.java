package com.hazirati.app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
  private ValueCallback<Uri[]> picker;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(this, "Android");
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (picker != null) picker.onReceiveValue(null);
        picker = cb;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        startActivityForResult(i, 1);
        return true;
      }
    });
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && picker != null) {
      picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      picker = null;
    }
  }
  @JavascriptInterface public void save(String name, String text) {
    String msg = "تم الحفظ في التنزيلات";
    try {
      ContentValues v = new ContentValues();
      v.put(MediaStore.Downloads.DISPLAY_NAME, name);
      Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
      try (OutputStream o = getContentResolver().openOutputStream(u)) {
        o.write(text.getBytes(StandardCharsets.UTF_8));
      }
    } catch (Exception e) { msg = "تعذر حفظ الملف"; }
    final String m = msg;
    runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show());
  }
}
