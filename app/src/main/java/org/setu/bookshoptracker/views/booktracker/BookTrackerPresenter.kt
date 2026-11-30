package org.setu.bookshoptracker.views.booktracker

import android.content.Intent
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Book
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class BookTrackerPresenter(private val view: BookTrackerView) {

    var bookshopId: Long = -1L

    init {
        bookshopId = view.intent.getLongExtra("bookshopId", -1L)
    }

    fun doSetupShopTitle() {
        val bookshop = AppData.bookshops.findOne(bookshopId)
        if (bookshop != null) {
            view.showShopTitle("Books Bought at ${bookshop.name}")
        } else {
            view.showShopTitle("Books Bought")
        }
    }

    fun getBooks(): List<Book> {
        return AppData.books.findAllByBookshop(bookshopId)
    }

    fun doAddBook(title: String, author: String, isRead: Boolean) {
        if (title.isEmpty()) {
            view.showError("Please enter a book title")
            return
        }

        val book = Book(
            bookshopId = bookshopId,
            title = title,
            author = author,
            isRead = isRead
        )

        AppData.books.create(book)
        Timber.i("Presenter: Created book title=$title for shop id=$bookshopId")
        view.clearFormInputs()
        view.showToast("Book added")
        doRefreshList()
    }

    fun doToggleRead(book: Book) {
        AppData.books.update(book)
        Timber.d("Presenter: Updated read status for book id=${book.id}")
    }

    fun doDeleteBook(book: Book) {
        AppData.books.delete(book.id)
        Timber.i("Presenter: Deleted book id=${book.id}")
        doRefreshList()
    }

    fun doSearch(query: String) {
        val filtered = AppData.books.search(bookshopId = bookshopId, query = query)
        view.showBooks(filtered)
    }

    fun doRefreshList() {
        val query = view.getSearchQuery()
        doSearch(query)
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
            R.id.nav_edit -> {
                view.startActivity(Intent(view, SettingsView::class.java))
                true
            }
            else -> false
        }
    }
}