// Made with claudOct by 1982/Hexcode
package com.example.richlife

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

private const val CHANNEL_ID = "horn"
private const val NOTIFICATION_ID = 1
private const val VOLUME_CHECK_MS = 200L

/** Kornayı, stopService çağrılana kadar döngüde çalar. */
class HornService : Service() {

    private var player: MediaPlayer? = null
    private var previousVolume: Int? = null
    private val audioManager by lazy { getSystemService(AudioManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val volumeKeeper = object : Runnable {
        override fun run() {
            forceMaxVolume()
            handler.postDelayed(this, VOLUME_CHECK_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        if (player == null) {
            player = createPlayer()
            handler.post(volumeKeeper)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        player?.release()
        player = null
        handler.removeCallbacks(volumeKeeper)
        restoreVolume()
        super.onDestroy()
    }

    private fun createPlayer(): MediaPlayer? {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val sessionId = audioManager.generateAudioSessionId()
        return MediaPlayer.create(this, R.raw.korna, attributes, sessionId)?.apply {
            // Ekran kapalıyken işlemci uyumasın.
            setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            isLooping = true
            start()
        }
    }

    private fun forceMaxVolume() {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (previousVolume == null) previousVolume = current
        if (current < max) audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, max, 0)
    }

    private fun restoreVolume() {
        val volume = previousVolume ?: return
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
    }

    private fun buildNotification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW)
        )
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }
}
