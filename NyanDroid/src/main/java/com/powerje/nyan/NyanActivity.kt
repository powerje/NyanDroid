package com.powerje.nyan

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.IOException


class NyanActivity : AppCompatActivity() {
    private var nyanView: NyanView? = null
    private var player: MediaPlayer? = null
    private var toolbar: Toolbar? = null

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.nyan_activity)
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        ViewCompat.setOnApplyWindowInsetsListener(toolbar!!) { v, insets ->
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val layoutParams = v.layoutParams as ViewGroup.MarginLayoutParams
            layoutParams.topMargin = safeInsets.top
            layoutParams.leftMargin = safeInsets.left
            layoutParams.rightMargin = safeInsets.right
            v.layoutParams = layoutParams

            WindowInsetsCompat.CONSUMED
        }
    }

    public override fun onResume() {
        super.onResume()

        if (player == null) {
            player = MediaPlayer.create(this, R.raw.dyan_loop)
            player!!.isLooping = true
        } else {
            player!!.start()
        }

        player!!.setScreenOnWhilePlaying(true)

        try {
            player!!.prepare()
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        player?.run {
            setOnPreparedListener {
                it.start()
            }
        }

        nyanView = findViewById(R.id.nyan_view)
        nyanView!!.start()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_set_wallpaper -> openWallpaperPreview()
            R.id.menu_settings -> startActivity(Intent(this@NyanActivity, NyanSettingsActivity::class.java))
        }
        return true
    }

    private fun openWallpaperPreview() {
        val preview = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
            ComponentName(this, NyanPaper::class.java)
        )
        val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)

        if (!tryStartActivity(preview) && !tryStartActivity(chooser)) {
            Toast.makeText(this, R.string.set_wallpaper_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun tryStartActivity(intent: Intent): Boolean =
        try {
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    public override fun onPause() {
        super.onPause()
        player?.pause()
        nyanView?.cancel()
        nyanView = null
    }

    public override fun onStop() {
        super.onStop()
        nyanView?.cancel()
        nyanView = null
        System.gc()
    }

    public override fun onDestroy() {
        super.onDestroy()
        nyanView = null
    }
}