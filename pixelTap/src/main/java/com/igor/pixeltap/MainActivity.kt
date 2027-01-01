package com.igor.pixeltap
import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
class MainActivity: Activity() {
 private lateinit var web: WebView
 private var pending: PermissionRequest? = null
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  web=WebView(this)
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.allowFileAccess=true
  web.webViewClient=WebViewClient()
  web.webChromeClient=object: WebChromeClient() {
   override fun onPermissionRequest(request: PermissionRequest) {
    runOnUiThread {
     if (!request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) { request.deny(); return@runOnUiThread }
     if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
     else { pending=request; requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),41) }
    }
   }
  }
  setContentView(web)
  web.loadUrl("file:///android_asset/index.html")
 }
 @Deprecated("Deprecated in Android")
 override fun onRequestPermissionsResult(code:Int, permissions:Array<out String>, results:IntArray) {
  super.onRequestPermissionsResult(code,permissions,results)
  if(code==41) { val p=pending; pending=null; if(results.isNotEmpty() && results[0]==PackageManager.PERMISSION_GRANTED) p?.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) else p?.deny() }
 }
 override fun onDestroy() { if(::web.isInitialized) { web.loadUrl("about:blank"); web.destroy() }; super.onDestroy() }
}