package org.setu.bookshoptracker.views.maplist

import android.content.Intent
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Bookshop
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshop.BookshopView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class MapListPresenter(private val view: MapListView) {

    var selectedBookshop: Bookshop? = null

    fun getBookshops(): List<Bookshop> {
        return AppData.bookshops.findAll()
    }

    fun doMarkerSelected(shop: Bookshop) {
        selectedBookshop = shop
        Timber.d("Presenter: Marker selected for shop id=${shop.id}")
        view.showShopDetails(shop)
    }

    fun doEditSelectedBookshop() {
        selectedBookshop?.let { shop ->
            Timber.d("Presenter: Editing selected bookshop id=${shop.id}")
            val intent = Intent(view, BookshopView::class.java)
            intent.putExtra("id", shop.id)
            view.startActivity(intent)
        }
    }

    fun doPopulateMap() {
        val shops = getBookshops()
        if (shops.isEmpty()) {
            view.showEmptyMap()
        } else {
            view.showBookshopMarkers(shops)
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
            R.id.nav_edit -> {
                view.startActivity(Intent(view, SettingsView::class.java))
                true
            }
            else -> false
        }
    }
}