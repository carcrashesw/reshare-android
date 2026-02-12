package com.reshare.app.ui

import android.annotation.TargetApi
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.reshare.app.R
import com.reshare.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var webView: WebView

    // 用于与 JS 通信的接口
    inner class JsInterface {
        @android.webkit.JavascriptInterface
        fun sendData(jsonData: String) {
            Log.d("ReShare", "Received JSON from JS: $jsonData")
            runOnUiThread {
                binding.debugText.text = "✅ Data received:\n$jsonData"
            }
        }

        @android.webkit.JavascriptInterface
        fun log(message: String) {
            Log.d("ReShare", "[JS] $message")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        webView = binding.webView
        initWebView()
        loadUrl()
    }

    private fun initWebView() {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.cacheMode = WebSettings.LOAD_NO_CACHE

        // 允许跨域（重要：m.weibo.cn 需要）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webView.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        // 设置 UserAgent 为手机端
        webView.settings.userAgentString = "Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.0 Mobile/15E148 Safari/604.1"

        // 注入 JS Interface
        webView.addJavascriptInterface(JsInterface(), "Android")

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                Log.d("ReShare", "Page finished: $url")
                startDataExtraction()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                // 可选：显示加载进度
            }
        }
    }

    private fun loadUrl() {
        binding.debugText.text = "Loading m.weibo.cn..."
        webView.loadUrl("https://m.weibo.cn")
    }

    /**
     * 注入 JS 脚本，尝试提取微博数据
     */
    private fun startDataExtraction() {
        val jsScript = """
            (function() {
                // 1. 尝试获取 window.__INITIAL_STATE__ (微博常用)
                if (window.__INITIAL_STATE__) {
                    Android.sendData(JSON.stringify({
                        source: 'INITIAL_STATE',
                        data: window.__INITIAL_STATE__
                    }));
                    return;
                }

                // 2. 尝试获取页面中的 JSON 脚本块
                const scripts = document.getElementsByTagName('script');
                for (let i = 0; i < scripts.length; i++) {
                    const content = scripts[i].innerHTML;
                    if (content.includes('renderAfter')) {
                        const match = content.match(/renderAfter\s*\(\s*(\{[\s\S]*?\})\s*\)/);
                        if (match && match[1]) {
                             Android.sendData(JSON.stringify({
                                source: 'renderAfter',
                                data: JSON.parse(match[1])
                            }));
                            return;
                        }
                    }
                }

                // 3. 如果都找不到
                Android.log('No data found via DOM');
            })();
        """.trimIndent()

        webView.evaluateJavascript(jsScript) { result ->
            Log.d("ReShare", "JS evaluation result: $result")
        }
    }

    /**
     * 刷新数据（由按钮触发）
     */
    fun refreshData(view: android.view.View) {
        webView.reload()
    }
}
