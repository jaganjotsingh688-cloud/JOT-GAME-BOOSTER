
package com.jotgamebooster

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.IntentFilter
import android.content.BroadcastReceiver
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import java.net.Socket
import java.net.InetSocketAddress
import kotlin.concurrent.thread
import kotlin.math.abs

class MainActivity : Activity() {

    private lateinit var temperature: TextView
    private lateinit var warning: TextView
    private lateinit var ping: TextView
    private lateinit var vpn: TextView

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val temp = intent?.getIntExtra(
                "temperature", -1
            ) ?: -1

            if (temp >= 0) {
                val celsius = temp / 10f
                temperature.text = "%.1f °C".format(celsius)

                warning.text = when {
                    celsius >= 45f -> "HOT! Stop gaming and let phone cool."
                    celsius >= 40f -> "Warm: Take a gaming break."
                    else -> "Temperature looks comfortable."
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        createDashboard()
    }

    private fun createDashboard() {
        val blue = Color.rgb(100, 215, 255)
        val dark = Color.rgb(7, 24, 43)
        val panel = Color.rgb(16, 48, 73)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 35, 22, 24)
            setBackgroundColor(dark)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val title = TextView(this).apply {
            text = "❄ JOT GAME BOOSTER"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        addText(root, "ULTIMATE GAMING CONTROL", 13f, blue)

        addCard(root, panel) {
            addText(this, "❄ PHONE COOLER", 19f, blue)

            temperature = TextView(this).apply {
                text = "-- °C"
                textSize = 38f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }
            addView(temperature)

            warning = TextView(this).apply {
                text = "Reading battery temperature..."
                textSize = 14f
                setTextColor(blue)
                gravity = Gravity.CENTER
            }
            addView(warning)
        }

        addCard(root, panel) {
            addText(this, "NETWORK PING", 19f, blue)

            ping = TextView(this).apply {
                text = "Not tested"
                textSize = 24f
                setTextColor(Color.WHITE)
            }
            addView(ping)

            addButton(this, "TEST PING") {
                testPing()
            }
        }

        addCard(root, panel) {
            addText(this, "GAME MODE", 19f, blue)

            addText(
                this,
                "Prepare your phone for gaming",
                14f,
                Color.WHITE
            )

            addButton(this, "PREPARE GAMING") {
                Toast.makeText(
                    this@MainActivity,
                    "Close unnecessary apps and enable Performance mode.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        addCard(root, panel) {
            addText(this, "VPN BOOST", 19f, blue)

            vpn = TextView(this).apply {
                text = "VPN: Not connected"
                textSize = 16f
                setTextColor(Color.WHITE)
            }
            addView(vpn)

            addText(
                this,
                "VPN integration will be added in the next stage.",
                12f,
                blue
            )
        }

        addText(
            root,
            "JOT GAME BOOSTER • VERSION 1.0",
            12f,
            blue
        )

        setContentView(scroll)
    }

    private fun addCard(
        root: LinearLayout,
        color: Int,
        content: LinearLayout.() -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = 28f
            }
            content()
        }

        val params = LinearLayout.LayoutParams(
            -1, -2
        ).apply {
            setMargins(0, 20, 0, 0)
        }

        root.addView(card, params)
    }

    private fun addText(
        root: LinearLayout,
        value: String,
        size: Float,
        color: Int
    ) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(5, 9, 5, 9)
        }
        root.addView(view)
    }

    private fun addButton(
        root: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        root.addView(button)
    }

    private fun testPing() {
        ping.text = "Testing..."

        thread {
            val samples = mutableListOf<Long>()
            var failures = 0

            repeat(6) {
                val start = System.nanoTime()

                try {
                    Socket().use { socket ->
                        socket.connect(
                            InetSocketAddress("1.1.1.1", 443),
                            2500
                        )
                    }

                    samples.add(
                        (System.nanoTime() - start) / 1_000_000
                    )
                } catch (_: Exception) {
                    failures++
                }

                Thread.sleep(200)
            }

            val result = if (samples.isEmpty()) {
                "Connection failed"
            } else {
                val average = samples.average()
                val jitter = if (samples.size > 1) {
                    samples.zipWithNext { a, b ->
                        abs(a - b).toDouble()
                    }.average()
                } else 0.0

                "TCP: %.0f ms\nJitter: %.0f ms\nFailures: %d/6".format(
                    average, jitter, failures
                )
            }

            runOnUiThread {
                ping.text = result
            }
        }
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(receiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }
}
