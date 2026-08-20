package com.nslapkcompiler.generated.nslapp

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import com.nslapkcompiler.generated.nslapp.generated.main
import com.nslapkcompiler.generated.nslapp.generated.NslUiAndroidBridge

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        setContentView(ScrollView(this).apply { addView(container) })

        main()
        NslUiAndroidBridge.render(this, container)
    }
}