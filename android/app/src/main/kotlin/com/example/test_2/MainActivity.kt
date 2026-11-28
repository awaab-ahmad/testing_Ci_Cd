package com.example.test_2

// for android url launching
import android.content.Intent
import android.net.Uri
import android.content.ActivityNotFoundException

import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.widget.Toast
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    val channel = "method_Channel_work"
    override fun configureFlutterEngine(flutterEng: FlutterEngine) {
        super.configureFlutterEngine(flutterEng)

        MethodChannel(flutterEng.dartExecutor.binaryMessenger, channel).setMethodCallHandler { call, result ->
            when (call.method) {
                "get_battery_percentage" -> {
                    val batteryPercentile = getBatteryPercentile()
                    Toast.makeText(context, "Battery is: $batteryPercentile", Toast.LENGTH_LONG).show()
                    result.success("The Battery is: $batteryPercentile")
                }

                "add_numbers" -> {
                    val a = call.argument<Int>("val1") ?: 0
                    val b = call.argument<Int>("val2") ?: 0

                    if (a < 0 || b < 0) {
                        result.error("Wrong values", "", "")
                    } else result.success(a + b)
                }

                "device_details" -> {
                    var deviceDetails = getDeviceDetails()
                    result.success(deviceDetails)
                }

                "error_handling" -> {
                    val value = call.argument<Int>("number")
                    when {
                        value == null -> {
                            result.error("INVALID_ARG", "number is missing", null)
                        }

                        value != 2 -> {
                            Toast.makeText(context, "Please enter 2", Toast.LENGTH_LONG).show()
                            result.error("INVALID_VALUE", "Please enter 2", null)
                        }

                        else -> {
                            Toast.makeText(context, "Value is perfect", Toast.LENGTH_LONG).show()
                            result.success("Value is perfect")
                        }
                    }
                }

                "opening_url" -> {
                    val url = call.argument<String>("url")
                    openingUrl(url!!, result)
                }
            }

        }
    }

    // making the function for getting the battery level
    private fun getBatteryPercentile(): Int? {
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return null
        val value = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return if (value in 0..100) value else null
    }

    private fun getDeviceDetails(): Map<String, Any> {
        return mapOf(
            "android_version" to Build.VERSION.RELEASE,
            "android_api" to Build.VERSION.SDK_INT,
            "android_model" to Build.MODEL,
            "android_brand" to Build.BRAND,
            "android_device" to Build.DEVICE
        )
    }

    private fun openingUrl(url: String, result: MethodChannel.Result) {
        if (url.isBlank()) {
            result.error("Invalid URl", "Please fill it first", url)
        } else {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
                Toast.makeText(context, "URl is opened", Toast.LENGTH_LONG).show()
                result.success("The url is opened")
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, "Unable due to issues", Toast.LENGTH_LONG).show()
            }
        }
    }
}