package com.mahmoudsultan.pinghelper

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 12, 15)
    private val card = Color.rgb(27, 27, 33)
    private val red = Color.rgb(235, 45, 61)
    private val white = Color.WHITE
    private val grey = Color.rgb(170, 171, 180)
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var pingValue: TextView
    private lateinit var status: TextView
    private lateinit var testButton: Button
    private lateinit var minValue: TextView
    private lateinit var maxValue: TextView
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
    }

    private fun rounded(color: Int, radius: Float = 22f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun params(width: Int = -1, height: Int = -2) = LinearLayout.LayoutParams(width, height)

    private fun buildUi() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 28)
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        brand.addView(text("محمود السلطان", 27f, white, true))
        brand.addView(text("PING • GAMING ASSISTANT", 10f, grey, true).apply { letterSpacing = 0.16f; setPadding(0, 4, 0, 0) })
        val logo = TextView(this).apply {
            text = "MS"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(red, 18f)
        }
        header.addView(brand)
        header.addView(logo, params(52, 52))
        root.addView(header, params())

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(65, 18, 27), Color.rgb(31, 22, 28), card)).apply { cornerRadius = 28f }
        }
        val pill = text("●  EUROPE CONNECTION TEST", 11f, Color.rgb(255, 137, 147), true)
        hero.addView(pill)
        hero.addView(text("افحص اتصالك قبل اللعب", 22f, white, true).apply { setPadding(0, 14, 0, 5) })
        hero.addView(text("اختبار استجابة الشبكة إلى نقطة اختبار أوروبية.", 13f, grey))
        val pingPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 20, 16, 18)
            background = rounded(Color.rgb(18, 18, 23), 22f)
        }
        pingPanel.addView(text("EUROPE TEST LATENCY", 10f, grey, true))
        pingValue = text("--", 54f, red, true).apply { setPadding(0, 2, 0, 0) }
        pingPanel.addView(pingValue)
        pingPanel.addView(text("milliseconds  •  ms", 11f, grey))
        val panelParams = params()
        panelParams.topMargin = 20
        hero.addView(pingPanel, panelParams)
        status = text("جاهز لفحص الاتصال", 13f, white).apply { gravity = Gravity.CENTER; setPadding(0, 15, 0, 0) }
        hero.addView(status)
        root.addView(hero, params())

        testButton = Button(this).apply {
            text = "ابدأ فحص أوروبا"
            textSize = 16f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = rounded(red, 18f)
            setOnClickListener { runEuropeTest() }
        }
        val btnParams = params(-1, 58).apply { topMargin = 17 }
        root.addView(testButton, btnParams)

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val minCard = statCard("أقل استجابة", "-- ms")
        minValue = minCard.second
        val maxCard = statCard("أعلى استجابة", "-- ms")
        maxValue = maxCard.second
        stats.addView(minCard.first, LinearLayout.LayoutParams(0, 96, 1f).apply { marginEnd = 7 })
        stats.addView(maxCard.first, LinearLayout.LayoutParams(0, 96, 1f).apply { marginStart = 7 })
        val statsParams = params()
        statsParams.topMargin = 14
        root.addView(stats, statsParams)

        val server = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 16, 17, 16)
            background = rounded(card)
        }
        server.addView(text("نقطة الاختبار", 15f, white, true))
        server.addView(text("AWS Europe (Ireland) • s3.eu-west-1.amazonaws.com:443", 11f, grey).apply { setPadding(0, 7, 0, 0) })
        val serverParams = params()
        serverParams.topMargin = 14
        root.addView(server, serverParams)

        val info = text("مهم: هذا يقيس زمن فتح اتصال آمن مع نقطة اختبار في منطقة أيرلندا الأوروبية، وليس بنج سيرفر PUBG. لا يغيّر مسار اتصال اللعبة ولا يضمن خفض البنج. نتيجة اللعبة قد تختلف حسب مزود الإنترنت والسيرفر المختار داخل PUBG.", 12f, grey)
        info.setLineSpacing(3f, 1f)
        info.setPadding(3, 17, 3, 0)
        root.addView(info, params())
        root.addView(text("نصائح سريعة: استخدم Wi‑Fi ثابتًا أو شبكة قوية، أوقف التنزيلات، وقلّل الأجهزة المتصلة بالراوتر.", 12f, white).apply { setPadding(3, 15, 3, 0) }, params())

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun statCard(label: String, initial: String): Pair<LinearLayout, TextView> {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(card)
            setPadding(8, 12, 8, 12)
        }
        box.addView(text(label, 12f, grey))
        val value = text(initial, 20f, white, true).apply { setPadding(0, 7, 0, 0) }
        box.addView(value)
        return Pair(box, value)
    }

    private fun runEuropeTest() {
        if (running) return
        running = true
        testButton.isEnabled = false
        testButton.alpha = 0.65f
        testButton.text = "جارٍ فحص الاتصال..."
        status.text = "جارٍ الاتصال بنقطة الاختبار الأوروبية"
        pingValue.text = "..."
        minValue.text = "-- ms"
        maxValue.text = "-- ms"
        thread {
            val results = mutableListOf<Long>()
            repeat(5) {
                try {
                    Socket().use { socket ->
                        val start = System.nanoTime()
                        socket.connect(InetSocketAddress("s3.eu-west-1.amazonaws.com", 443), 4000)
                        results.add((System.nanoTime() - start) / 1_000_000)
                    }
                } catch (_: Exception) { }
                Thread.sleep(300)
            }
            handler.post {
                running = false
                testButton.isEnabled = true
                testButton.alpha = 1f
                testButton.text = "إعادة فحص أوروبا"
                if (results.isNotEmpty()) {
                    val average = results.average().toLong()
                    pingValue.text = average.toString()
                    minValue.text = "${results.minOrNull()} ms"
                    maxValue.text = "${results.maxOrNull()} ms"
                    status.text = when {
                        average < 70 -> "استجابة جيدة إلى نقطة الاختبار الأوروبية"
                        average < 150 -> "استجابة متوسطة إلى نقطة الاختبار الأوروبية"
                        else -> "الاستجابة مرتفعة؛ افحص جودة شبكتك"
                    }
                } else {
                    pingValue.text = "--"
                    status.text = "تعذّر الوصول إلى نقطة الاختبار. تحقق من الإنترنت أو جرّب لاحقًا."
                }
            }
        }
    }
}
