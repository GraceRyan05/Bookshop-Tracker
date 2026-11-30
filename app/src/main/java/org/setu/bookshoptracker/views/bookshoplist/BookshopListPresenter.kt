package org.setu.bookshoptracker.views.bookshoplist

import android.content.Intent
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Bookshop
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.booktracker.BookTrackerView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class BookshopListPresenter(private val view: BookshopListView) {

    // Returns all bookshops from the store
    fun getBookshops(): List<Bookshop> {
        return AppData.bookshops.findAll()
    }

    // Opens edit screen for the selected bookshop
    fun doEditBookshop(bookshop: Bookshop) {
        Timber.d("Presenter: Editing bookshop id=${bookshop.id}")
        val intent = Intent(view, BookshopView::class.java)
        intent.putExtra("id", bookshop.id)
        view.startActivity(intent)
    }

    // Displays deletion confirmation dialog for the selected bookshop
    fun doConfirmDeleteBookshop(bookshop: Bookshop) {
        Timber.d("Presenter: Prompting deletion for bookshop id=${bookshop.id}")
        view.showDeleteConfirmationDialog(bookshop)
    }

    // Executes confirmed deletion from the store
    fun doDeleteBookshop(bookshopId: Long) {
        Timber.d("Presenter: Deleting bookshop id=$bookshopId")
        AppData.bookshops.delete(bookshopId)
        view.showBookshops(getBookshops())
    }

    // Opens book tracker screen for managing a shop's books
    fun doManageBooks(bookshop: Bookshop) {
        Timber.d("Presenter: Managing books for shop id=${bookshop.id}")
        val intent = Intent(view, BookTrackerView::class.java)
        intent.putExtra("bookshopId", bookshop.id)
        view.startActivity(intent)
    }

    // Searches bookshops in memory
    fun doSearch(query: String) {
        val filtered = AppData.bookshops.search(query = query)
        view.showBookshops(filtered)
    }

    // Handles bottom navigation items
    fun doNavigate(itemId: Int): Boolean {
        return when (itemId) {
            R.id.nav_home -> {
                view.startActivity(Intent(view, MainMenuView::class.java))
                view.finish()
                true
            }
            R.id.nav_bookshops -> true
            R.id.nav_add -> {
                view.startActivity(Intent(view, BookshopView::class.java))
                true
            }
            R.id.nav_books -> {
                view.startActivity(Intent(view, AllBooksView::class.java))
                true
            }
            R.id.nav_edit -> {
                view.startActivity(Intent(view, SettingsView::class.java))
                true
            }
            else -> false
        }
    }
}