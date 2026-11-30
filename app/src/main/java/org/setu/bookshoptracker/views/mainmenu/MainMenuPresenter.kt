package org.setu.bookshoptracker.views.mainmenu

import android.content.Intent
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.maplist.MapListView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class MainMenuPresenter(private val view: MainMenuView) {

    fun doShowBookshops() {
        Timber.d("Presenter: Launching BookshopListView")
        view.startActivity(Intent(view, BookshopListView::class.java))
    }

    fun doShowAllBooks() {
        Timber.d("Presenter: Launching AllBooksView")
        view.startActivity(Intent(view, AllBooksView::class.java))
    }

    fun doShowAddBookshop() {
        Timber.d("Presenter: Launching BookshopView")
        view.startActivity(Intent(view, BookshopView::class.java))
    }

    fun doShowMap() {
        Timber.d("Presenter: Launching MapListView")
        view.startActivity(Intent(view, MapListView::class.java))
    }

    fun doShowSettings() {
        Timber.d("Presenter: Launching SettingsView")
        view.startActivity(Intent(view, SettingsView::class.java))
    }
}