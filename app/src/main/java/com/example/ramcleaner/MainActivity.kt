package com.example.ramcleaner

import android.app.ActivityManager
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var info: TextView
    private lateinit var bar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        info = findViewById(R.id.info)
        bar = findViewById(R.id.bar)
        findViewById<Button>(R.id.clean).setOnClickListener { clean() }
        refresh()
    }

    private fun memInfo(): ActivityManager.MemoryInfo {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        return ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }

    private fun mb(b: Long) = b / 1024 / 1024

    private fun refresh() {
        val m = memInfo()
        val used = m.totalMem - m.availMem
        info.text = "Занято: ${mb(used)} МБ из ${mb(m.totalMem)} МБ\nСвободно: ${mb(m.availMem)} МБ"
        bar.max = 100
        bar.progress = (used * 100 / m.totalMem).toInt()
    }

    private fun clean() {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val before = memInfo().availMem

        packageManager.getInstalledApplications(0)
            .filter { it.packageName != packageName && (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .forEach { am.killBackgroundProcesses(it.packageName) }

        cacheDir.deleteRecursively()
        externalCacheDir?.deleteRecursively()

        Handler(Looper.getMainLooper()).postDelayed({
            refresh()
            val freed = mb(memInfo().availMem - before).coerceAtLeast(0)
            Toast.makeText(this, "Освобождено: $freed МБ", Toast.LENGTH_LONG).show()
        }, 1500)
    }
}
