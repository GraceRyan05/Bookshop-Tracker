package org.setu.bookshoptracker.views.settings

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.switchmaterial.SwitchMaterial
import org.setu.bookshoptracker.R

class SettingsView : AppCompatActivity() {

    private lateinit var presenter: SettingsPresenter
    private lateinit var totalShopsText: TextView
    private lateinit var totalBooksText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        presenter = SettingsPresenter(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        totalShopsText = findViewById(R.id.totalShopsText)
        totalBooksText = findViewById(R.id.totalBooksText)

        val darkModeSwitch = findViewById<SwitchMaterial>(R.id.darkModeSwitch)
        darkModeSwitch.isChecked = (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES)

        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            presenter.doToggleDarkMode(isChecked)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_edit
        bottomNav.setOnItemSelectedListener { item -> presenter.doNavigate(item.itemId) }

        presenter.doLoadStats()
    }

    override fun onResume() {
        super.onResume()
        presenter.doLoadStats()
    }

    fun showStats(totalShops: Int, totalBooks: Int) {
        totalShopsText.text = "Total Bookshops: $totalShops"
        totalBooksText.text = "Total Books Tracked: $totalBooks"
    }
}