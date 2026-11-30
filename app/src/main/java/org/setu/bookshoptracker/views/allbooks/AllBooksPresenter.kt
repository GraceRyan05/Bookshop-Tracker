package org.setu.bookshoptracker.views.allbooks

import android.content.Intent
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Book
import org.setu.bookshoptracker.main.ReadFilter
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class AllBooksPresenter(private val view: AllBooksView) {

    var currentFilter = ReadFilter.ALL

    fun getFilteredBooks(): List<Book> {
        val query = view.getSearchQuery()
        return AppData.books.findAllAndFilter(currentFilter, query)
    }

    fun doToggleRead(book: Book) {
        AppData.books.update(book)
        Timber.d("Presenter: Updated read status for book id=${book.id}")
        doRefreshList()
    }

    fun doDeleteBook(book: Book) {
        AppData.books.delete(book.id)
        Timber.i("Presenter: Deleted book id=${book.id}")
        doRefreshList()
    }

    fun doSetFilter(checkedId: Int) {
        currentFilter = when (checkedId) {
            R.id.chipRead -> ReadFilter.READ_ONLY
            R.id.chipUnread -> ReadFilter.UNREAD_ONLY
            else -> ReadFilter.ALL
        }
        doRefreshList()
    }

    fun doRefreshList() {
        view.showBooks(getFilteredBooks())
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
            R.id.nav_books -> true
            R.id.nav_edit -> {
                view.startActivity(Intent(view, SettingsView::class.java))
                true
            }
            else -> false
        }
    }
}