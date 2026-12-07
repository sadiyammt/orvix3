
package app.orvix.securebackup

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Local-only network dashboard.
 * Does not send router, hotspot, MAC, IP or device information
 * to the Worker.
 */
class SmartAdminActivity : AppCompatActivity() {

    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var details: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        renderNetworkMode()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            renderNetworkMode()
        }
    }

    private fun buildUi() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(0xFFF4F6FC.toInt())
        }

        val scroll = android.widget.ScrollView(this).apply {
            addView(root)
        }

        setContentView(scroll)

        root.addView(TextView(this).apply {
            text = "OrviX"
            textSize = 30f
            setTextColor(0xFF635BFF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        root.addView(TextView(this).apply {
            text = "Smart Admin Panel"
            textSize = 19f
            setTextColor(0xFF17213A.toInt())
            setPadding(0, 0, 0, dp(18))
        })

        status = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF087F68.toInt())
            setPadding(dp(16), dp(15), dp(16), dp(15))
            setBackgroundColor(0xFFE2F5EF.toInt())
        }

        root.addView(status, matchWidth())

        details = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF536078.toInt())
            setPadding(0, dp(14), 0, dp(18))
        }

        root.addView(details)
    }

    private fun renderNetworkMode() {

        root.removeViews(
            4,
            (root.childCount - 4).coerceAtLeast(0)
        )

        val cm = getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

        val network = cm.activeNetwork
        val caps = network?.let {
            cm.getNetworkCapabilities(it)
        }

        val wifi =
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        val cellular =
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        when {
            wifi -> showWifiPanel()

            cellular -> showHotspotPanel()

            else -> {
                status.text =
                    "No active Wi-Fi or mobile-data connection"

                details.text =
                    "Connect to Wi-Fi to view the router panel, or enable SIM mobile data to view Android Hotspot settings."

                addAction("Refresh connection") {
                    renderNetworkMode()
                }
            }
        }
    }

    private fun showWifiPanel() {

        val gateway = try {

            @Suppress("DEPRECATION")
            val wifiManager =
                applicationContext.getSystemService(
                    Context.WIFI_SERVICE
                ) as WifiManager

            @Suppress("DEPRECATION")
            val raw = wifiManager.dhcpInfo?.gateway ?: 0

            if (raw == 0) {
                ""
            } else {
                String.format(
                    "%d.%d.%d.%d",
                    raw and 0xff,
                    raw shr 8 and 0xff,
                    raw shr 16 and 0xff,
                    raw shr 24 and 0xff
                )
            }

        } catch (_: Exception) {
            ""
        }

        status.text = "● Wi-Fi connected — Router Admin Mode"

        details.text = buildString {
            append(
                "Your phone is connected to Wi-Fi. The router's local login page can be opened below."
            )

            if (gateway.isNotBlank()) {
                append("\n\nDetected router gateway: $gateway")
            }

            append(
                "\n\nRouter controls depend on the router model and its supported interface. Sign in with the router's own admin credentials. OrviX does not collect or upload router information."
            )
        }

        addAction("Open router admin page") {

            if (gateway.isBlank()) {

                Toast.makeText(
                    this,
                    "Router address could not be detected. Check Wi-Fi details.",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                val url = "http://$gateway/"

                try {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            android.net.Uri.parse(url)
                        )
                    )
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "No browser available",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        addAction(
            "Refresh network",
            secondary = true
        ) {
            renderNetworkMode()
        }
    }

    private fun showHotspotPanel() {

        status.text =
            "● SIM mobile data active — Hotspot Mode"

        details.text =
            "Mobile data is active. Android controls hotspot settings. Depending on your Vivo / Android version, the system may ask you to confirm before changing hotspot options. Android does not allow ordinary apps to silently switch hotspot on or off."

        addAction("Open Android Hotspot settings") {

            val intents = listOf(
                Intent("android.settings.TETHER_SETTINGS"),
                Intent(Settings.ACTION_WIRELESS_SETTINGS)
            )

            var opened = false

            for (intent in intents) {
                try {
                    startActivity(intent)
                    opened = true
                    break
                } catch (_: Exception) {
                    // Try the next settings screen.
                }
            }

            if (!opened) {
                Toast.makeText(
                    this,
                    "Hotspot settings are unavailable on this device",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        addAction(
            "Refresh network",
            secondary = true
        ) {
            renderNetworkMode()
        }
    }

    /**
     * Button helper.
     * Action is now the final parameter so trailing lambdas
     * work correctly with secondary buttons.
     */
    private fun addAction(
        label: String,
        secondary: Boolean = false,
        action: () -> Unit
    ) {

        val button = Button(this).apply {

            text = label
            isAllCaps = false

            setOnClickListener {
                action()
            }

            if (secondary) {
                setTextColor(0xFF635BFF.toInt())
            }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                -1,
                dp(54)
            ).apply {
                bottomMargin = dp(10)
            }
        )
    }

    private fun matchWidth(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(-1, -2)
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
