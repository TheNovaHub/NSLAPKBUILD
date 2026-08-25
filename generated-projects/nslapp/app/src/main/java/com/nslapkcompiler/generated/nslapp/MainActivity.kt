package com.nslapkcompiler.generated.nslapp

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import com.nslapkcompiler.generated.nslapp.generated.main
// (no UI block in this NSL program -- NslUiAndroidBridge is not generated, so it is not imported)

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        setContentView(ScrollView(this).apply { addView(container) })

        main()
        // (no UI block in this NSL program -- nothing to render)
    }
}