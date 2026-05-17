package com.raithavarta.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.raithavarta.data.SeedData
import com.raithavarta.data.TipDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.raithavarta.R.layout.activity_splash)

        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val dao = TipDatabase.getInstance(this@SplashActivity).tipDao()
                    if (dao.countTips() == 0) {
                        dao.insertAll(SeedData.tips())
                    }
                }.isSuccess
            }
            
            delay(1400)
            
            if (loaded) {
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            } else {
                Toast.makeText(this@SplashActivity, getString(com.raithavarta.R.string.database_error), Toast.LENGTH_LONG).show()
                // Even if DB fails, we should probably try to open MainActivity so user isn't stuck
                // or at least finish this activity.
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            }
            finish()
        }
    }
}
