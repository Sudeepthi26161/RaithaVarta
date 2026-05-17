package com.raithavarta.ui

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.raithavarta.utils.LocaleHelper

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val lang = LocaleHelper.getLanguage(newBase)
        super.attachBaseContext(LocaleHelper.setLocale(newBase, lang))
    }
}
