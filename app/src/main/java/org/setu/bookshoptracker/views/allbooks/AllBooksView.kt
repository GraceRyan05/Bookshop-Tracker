package org.setu.bookshoptracker.views.allbooks

import android.os.Bundle
import android.widget.Button
import android.widget.SearchView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.ChipGroup
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.adapters.BookAdapter
import org.setu.bookshoptracker.main.Book

class AllBooksView : AppCompatActivity() {

    private lateinit var presenter: AllBooksPresenter
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookAdapter
    private lateinit var searchBookView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_all_books)

        presenter = AllBooksPresenter(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        recyclerView = findViewById(R.id.allBooksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = BookAdapter(
            books = presenter.getFilteredBooks(),
            onReadToggle = { book -> presenter.doToggleRead(book) },
            onDelete = { book -> presenter.doDeleteBook(book) }
        )
        recyclerView.adapter = adapter

        val chipGroup = findViewById<ChipGroup>(R.id.readFilterChipGroup)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            presenter.doSetFilter(checkedIds.firstOrNull() ?: -1)
        }

        searchBookView = findViewById(R.id.searchBookView)
        searchBookView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                presenter.doRefreshList()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                presenter.doRefreshList()
                return true
            }
        })

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener { finish() }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_books
        bottomNav.setOnItemSelectedListener { item -> presenter.doNavigate(item.itemId) }
    }

    override fun onResume() {
        super.onResume()
        presenter.doRefreshList()
    }

    fun showBooks(books: List<Book>) {
        adapter.updateBooks(books)
    }

    fun getSearchQuery(): String {
        return if (::searchBookView.isInitialized) searchBookView.query.toString() else ""
    }
}