package com.reshare.app.webview

import android.content.Context
import android.util.Log
import android.webkit.JavascriptInterface

/**
 * WebView JS Interface
 * 用于接收 WebView 内 JS 发送过来的微博数据
 */
class WeiboJSIInterface(
    private val context: Context,
    private val onDataReceived: (String) -> Unit
) {

    @JavascriptInterface
    fun onWeiboData(data: String) {
        Log.d("WeiboJSI", "Data received: ${data.take(200)}...")
        onDataReceived(data)
    }

    @JavascriptInterface
    fun log(message: String) {
        Log.d("WeiboJSI", "[JS Log] $message")
    }
}
