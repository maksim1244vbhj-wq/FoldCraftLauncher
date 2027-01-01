package com.tungsten.fcl.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tungsten.fcl.R
import com.tungsten.fcl.setting.Accounts
import com.tungsten.fcl.setting.Profiles
import com.tungsten.fcl.ui.version.Versions
import com.tungsten.fclauncher.utils.FCLPath
import com.tungsten.fclcore.auth.offline.OfflineAccount
import com.tungsten.fcllibrary.component.FCLActivity
import java.io.File

class CustomLauncherActivity : FCLActivity() {

    private var selectedProfile: LauncherProfile? = null
    private var isDownloading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_main)

        val profiles = VisualProfilesData.getVisualPacks()
        if (profiles.isNotEmpty()) {
            selectedProfile = profiles[0]
        }

        val infoText = findViewById<TextView>(R.id.selected_profile_info)
        val usernameInput = findViewById<EditText>(R.id.edit_username)
        val launchBtn = findViewById<Button>(R.id.btn_launch)
        val recycler = findViewById<RecyclerView>(R.id.profiles_recycler)

        // Подставляем сохранённый ник, если он уже был
        Accounts.getSelectedAccount()?.let {
            usernameInput.setText(it.username)
        }

        // Настройка сетки карточек (MONOTON, DIMASIK, DELTA, ENERGY)
        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = ProfileAdapter(profiles) { profile ->
            if (!isDownloading) {
                selectedProfile = profile
                infoText.text = "${profile.title} • ${profile.mcVersion}"
            }
        }

        // Кнопки бокового меню (переход в стандартные разделы FCL для управления/настроек)
        findViewById<ImageButton>(R.id.nav_controls).setOnClickListener {
            finish()
            MainActivity.getInstance().uiManager.switchUI(MainActivity.getInstance().uiManager.controllerUI)
        }

        findViewById<ImageButton>(R.id.nav_settings).setOnClickListener {
            finish()
            MainActivity.getInstance().uiManager.switchUI(MainActivity.getInstance().uiManager.settingUI)
        }

        // Главная кнопка ИГРАТЬ
        launchBtn.setOnClickListener {
            if (isDownloading) return@setOnClickListener
            val current = selectedProfile ?: return@setOnClickListener

            // 1. Сохраняем никнейм игрока
            val nick = usernameInput.text.toString().trim().ifEmpty { "Player" }
            val offlineAcc = OfflineAccount(nick)
            Accounts.addAccount(offlineAcc)
            Accounts.setSelectedAccount(offlineAcc)

            // 2. Проверяем, установлена ли эта версия в папке .minecraft/versions
            val targetFclProfile = Profiles.getProfiles().find {
                it.version.equals(current.id, ignoreCase = true)
            }

            if (targetFclProfile != null) {
                // Версия уже установлена — запускаем сразу!
                launchGameNow(current.id)
            } else if (current.downloadUrl.isNotEmpty()) {
                // Версии нет, но есть ссылка — качаем и распаковываем автоматически
                isDownloading = true
                launchBtn.isEnabled = false
                val versionsDir = File(FCLPath.PRIVATE_COMMON_DIR, "versions")

                PackInstaller.downloadAndExtract(this, current.downloadUrl, versionsDir, object : PackInstaller.InstallCallback {
                    override fun onProgress(percent: Int) {
                        launchBtn.text = "ЗАГРУЗКА $percent%"
                    }

                    override fun onSuccess() {
                        isDownloading = false
                        launchBtn.isEnabled = true
                        launchBtn.text = "ИГРАТЬ"
                                                Profiles.init()

                        launchGameNow(current.id)
                    }

                    override fun onError(message: String?) {
                        isDownloading = false
                        launchBtn.isEnabled = true
                        launchBtn.text = "ИГРАТЬ"
                        Toast.makeText(this@CustomLauncherActivity, "Ошибка загрузки: $message", Toast.LENGTH_LONG).show()
                    }
                })
            } else {
                Toast.makeText(this, "Папка ${current.id} не найдена в versions!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun launchGameNow(versionId: String) {
        val profile = Profiles.getSelectedProfile()
        profile.selectedVersion = versionId
        Versions.launch(this, profile)
    }
}
