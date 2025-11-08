package com.padi.web2apk.ui.screen

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import org.luaj.Globals
import org.luaj.android.loadlayout
import org.luaj.lib.jse.CoerceJavaToLua
import org.luaj.lib.jse.JsePlatform

class LuaScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(com.google.android.material.R.style.Theme_Material3_DayNight)
        val path = intent.getStringExtra("path")

        val globals: Globals = JsePlatform.standardGlobals()

        // 创建滚动容器
        val scrollView = NestedScrollView(this)

        globals.set(
            "loadlayout", CoerceJavaToLua.coerce(
                loadlayout(
                    this,
                    globals = globals
                )
            )
        )

        globals.set("activity", CoerceJavaToLua.coerce(this))
        globals.set("this", CoerceJavaToLua.coerce(this))
        globals.set("context", CoerceJavaToLua.coerce(this))

        runCatching {
            globals.loadfile(path).call()
        }.onFailure {
            title = "Error"
            scrollView.addView(TextView(this).apply {
                setTextIsSelectable(true)
                text = it.message
                setPadding(16, 16, 16, 16)
            })
            setContentView(scrollView)
        }
    }
}