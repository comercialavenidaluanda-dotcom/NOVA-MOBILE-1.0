package com.nova.mobile

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout

class HealthPermissionsRationaleActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.WHITE)
        }
        val title = TextView(this).apply {
            text = "NOVA LIFE — Privacidade dos dados de saúde"
            textSize = 22f
            setTextColor(Color.rgb(16, 33, 61))
        }
        val body = TextView(this).apply {
            text = "O NOVA LIFE solicita apenas leitura dos passos através do Health Connect para apresentar um resumo diário de actividade. A autorização é opcional e pode ser revogada a qualquer momento nas definições do Health Connect. O NOVA não escreve nem envia estes dados para servidores. O registo de bem-estar permanece guardado localmente neste dispositivo."
            textSize = 16f
            setTextColor(Color.rgb(83, 101, 125))
            setPadding(0, 24, 0, 0)
        }
        container.addView(title, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        container.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(container)
    }
}
