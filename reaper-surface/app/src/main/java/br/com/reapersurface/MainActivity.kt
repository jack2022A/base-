package br.com.reapersurface

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.webkit.*
import android.widget.*

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var endpoint: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7,16,30)
        window.navigationBarColor = Color.rgb(7,16,30)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16,12,16,8)
            setBackgroundColor(Color.rgb(7,16,30))
        }
        root.addView(TextView(this).apply {
            text = "REAPER SURFACE"
            textSize = 21f
            setTextColor(Color.rgb(45,210,240))
            gravity = Gravity.CENTER_VERTICAL
        })
        endpoint = EditText(this).apply {
            setSingleLine(true)
            setText("http://192.168.15.2:8080")
            setTextColor(Color.WHITE)
            setHint("http://IP_DO_PC:8080")
        }
        root.addView(endpoint)
        root.addView(Button(this).apply {
            text = "CONECTAR"
            setOnClickListener { connect() }
        })
        status = TextView(this).apply {
            text = "Aguardando conexão com o Bridge Windows."
            setTextColor(Color.LTGRAY)
        }
        root.addView(status)
        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(v: WebView?, url: String?, icon: android.graphics.Bitmap?) {
                    status.text = "Conectando ao REAPER..."
                }
                override fun onPageFinished(v: WebView?, url: String?) {
                    status.text = "Painel carregado."
                }
                override fun onReceivedError(v: WebView?, req: WebResourceRequest?, err: WebResourceError?) {
                    if (req?.isForMainFrame == true) status.text = "Sem conexão. Confira Wi-Fi, IP, firewall e porta 8080."
                }
            }
            webChromeClient = WebChromeClient()
        }
        root.addView(browser, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        connect()
    }

    private fun connect() {
        val url = endpoint.text.toString().trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            status.text = "Endereço inválido."
            return
        }
        browser.loadUrl(url)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack() else super.onBackPressed()
    }
}
