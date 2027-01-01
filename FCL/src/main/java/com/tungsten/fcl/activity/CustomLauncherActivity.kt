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
import com.tungsten.fclcore.auth.offline.OfflineAccountFactory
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

        Accounts.getSelectedAccount()?.let {
            usernameInput.setText(it.username)
        }

        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = ProfileAdapter(profiles) { profile ->
            if (!isDownloading) {
                selectedProfile = profile
                infoText.text = "${profile.title} • ${profile.mcVersion}"
            }
        }

        findViewById<ImageButton>(R.id.nav_controls).setOnClickListener {
            finish()
            MainActivity.getInstance().uiManager.switchUI(MainActivity.getInstance().uiManager.controllerUI)
        }

        findViewById<ImageButton>(R.id.nav_settings).setOnClickListener {
            finish()
            MainActivity.getInstance().uiManager.switchUI(MainActivity.getInstance().uiManager.settingUI)
        }

        launchBtn.setOnClickListener {
            if (isDownloading) return@setOnClickListener
            val current = selectedProfile ?: return@setOnClickListener

            // 1. Создаём или выбираем оффлайн-аккаунт через фабрику FCL
            val nick = usernameInput.text.toString().trim().ifEmpty { "Player" }
            val existing = Accounts.getAccounts().find { it.username.equals(nick, ignoreCase = true) }
            if (existing != null) {
                Accounts.setSelectedAccount(existing)
            } else {
                val offlineAcc = OfflineAccountFactory(com.tungsten.fcl.setting.DownloadProviders.getDownloadProvider()).create(nick, java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:$nick").toByteArray()))


                Accounts.addAccount(offlineAcc)
                Accounts.setSelectedAccount(offlineAcc)
            }

            // 2. Проверяем наличие папки версии в .minecraft/versions
            val versionsDir = File(FCLPath.PRIVATE_COMMON_DIR, "versions")
            val versionFolder = File(versionsDir, current.id)
            val versionJar = File(versionFolder, "${current.id}.jar")

            if (versionFolder.exists() && versionJar.exists()) {
                launchGameNow(current.id)
            } else if (current.downloadUrl.isNotEmpty()) {
                isDownloading = true
                launchBtn.isEnabled = false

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
