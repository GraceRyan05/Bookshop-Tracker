package org.setu.bookshoptracker.views.settings

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import timber.log.Timber

class SettingsPresenter(private val view: SettingsView) {

    fun doLoadStats() {
        val totalShops = AppData.bookshops.findAll().size
        val totalBooks = AppData.bookshops.findAll().flatMap {
            AppData.books.findAllByBookshop(it.id)
        }.size

        Timber.d("Presenter: App stats totalShops=$totalShops, totalBooks=$totalBooks")
        view.showStats(totalShops, totalBooks)
    }

    fun doToggleDarkMode(isChecked: Boolean) {
        if (isChecked) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            Timber.i("Presenter: Enabled Dark Mode")
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            Timber.i("Presenter: Disabled Dark Mode")
        }
    }

    fun doNavigate(itemId: Int): Boolean {
        return when (itemId) {
            R.id.nav_home -> {
                view.startActivity(Intent(view, MainMenuView::class.java))
                view.finish()
                true
            }
            R.id.nav_bookshops -> {
                view.startActivity(Intent(view, BookshopListView::class.java))
                view.finish()
                true
            }
            R.id.nav_add -> {
                view.startActivity(Intent(view, BookshopView::class.java))
                true
            }
            R.id.nav_books -> {
                view.startActivity(Intent(view, AllBooksView::class.java))
                true
            }
            R.id.nav_edit -> true
            else -> false
        }
    }
}