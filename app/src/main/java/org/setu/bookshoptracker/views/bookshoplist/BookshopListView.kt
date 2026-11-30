package org.setu.bookshoptracker.views.bookshoplist

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.SearchView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.adapters.BookshopAdapter
import org.setu.bookshoptracker.main.Bookshop
import org.setu.bookshoptracker.main.BookshopListener
import org.setu.bookshoptracker.views.mainmenu.MainMenuView

class BookshopListView : AppCompatActivity(), BookshopListener {

    private lateinit var presenter: BookshopListPresenter
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookshopAdapter
    private lateinit var searchView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bookshop_list)

        presenter = BookshopListPresenter(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        recyclerView = findViewById(R.id.bookshopsRecyclerView)

        adapter = BookshopAdapter(
            bookshops = presenter.getBookshops(),
            listener = this,
            onManageBooks = { bookshop -> presenter.doManageBooks(bookshop) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        searchView = findViewById(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                presenter.doSearch(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                presenter.doSearch(newText.orEmpty())
                return true
            }
        })

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            startActivity(Intent(this, MainMenuView::class.java))
            finish()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_bookshops
        bottomNav.setOnItemSelectedListener { item -> presenter.doNavigate(item.itemId) }
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            val query = if (::searchView.isInitialized) searchView.query.toString() else ""
            presenter.doSearch(query)
        }
    }

    override fun onBookshopClick(bookshop: Bookshop) {
        presenter.doEditBookshop(bookshop)
    }

    override fun onBookshopLongClick(bookshop: Bookshop): Boolean {
        presenter.doConfirmDeleteBookshop(bookshop)
        return true
    }

    fun showBookshops(bookshops: List<Bookshop>) {
        adapter.updateBookshops(bookshops)
    }

    fun showDeleteConfirmationDialog(bookshop: Bookshop) {
        AlertDialog.Builder(this)
            .setTitle("Delete Bookshop")
            .setMessage("Are you sure you want to delete '${bookshop.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                presenter.doDeleteBookshop(bookshop.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}