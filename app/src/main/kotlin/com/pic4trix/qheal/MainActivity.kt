package com.pic4trix.qheal

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

  private var webViewRef: WebView? = null

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.argb(0xCC, 0x03, 0x06, 0x0E))
    )

    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
          val wv = webViewRef
          if (wv != null) {
            wv.evaluateJavascript(
              "(function(){ var m = document.getElementById('magicProtocol'); if(m && m.classList.contains('show')){ closeMagicModal(); return 'closed'; } return 'none'; })()"
            ) { result ->
              if (result != "\"closed\"") {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
              }
            }
          } else {
            isEnabled = false
            onBackPressedDispatcher.onBackPressed()
          }
        }
      }
    )

    setContent {
      QHealWebApp(
        modifier = Modifier
          .fillMaxSize()
          .background(ComposeColor(0xFF03060E)),
        onWebViewReady = { wv -> webViewRef = wv }
      )
    }
  }

  override fun onPause() {
    super.onPause()
    webViewRef?.onPause()
  }

  override fun onResume() {
    super.onResume()
    webViewRef?.onResume()
  }

  override fun onDestroy() {
    webViewRef?.destroy()
    webViewRef = null
    super.onDestroy()
  }

  @SuppressLint("SetJavaScriptEnabled")
  @Composable
  private fun QHealWebApp(
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView) -> Unit
  ) {
    AndroidView(
      modifier = modifier,
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
          )
          setBackgroundColor(Color.parseColor("#03060E"))
          isVerticalScrollBarEnabled = false
          isHorizontalScrollBarEnabled = false

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = true
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            useWideViewPort = true
            loadWithOverviewMode = true
          }

          webChromeClient = WebChromeClient()
          webViewClient = WebViewClient()
          addJavascriptInterface(AndroidBridge(ctx), "AndroidBridge")
          loadUrl("file:///android_asset/index.html")
          onWebViewReady(this)
        }
      }
    )
  }

  inner class AndroidBridge(private val context: Context) {

    @JavascriptInterface
    fun copyToClipboard(text: String) {
      runOnUiThread {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Q-HEAL", text))
      }
    }

    @JavascriptInterface
    fun setKeepScreenOn(enable: Boolean) {
      runOnUiThread {
        if (enable) {
          window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }
    }

    @JavascriptInterface
    fun saveWavBase64(fileName: String, base64Data: String) {
      try {
        val bytes = Base64.decode(base64Data, Base64.DEFAULT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "audio/wav")
            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Q-HEAL")
          }
          val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
          }
        } else {
          @Suppress("DEPRECATION")
          val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "Q-HEAL"
          )
          if (!dir.exists()) dir.mkdirs()
          FileOutputStream(File(dir, fileName)).use { it.write(bytes) }
        }
        runOnUiThread {
          Toast.makeText(context, "Guardado en Descargas/Q-HEAL/$fileName", Toast.LENGTH_LONG).show()
        }
      } catch (e: Exception) {
        runOnUiThread {
          Toast.makeText(context, "Error al guardar WAV: ${e.message}", Toast.LENGTH_LONG).show()
        }
      }
    }
  }
}
