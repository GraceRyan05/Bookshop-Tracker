package org.setu.bookshoptracker.views.booktracker

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.adapters.BookAdapter
import org.setu.bookshoptracker.main.Book

class BookTrackerView : AppCompatActivity() {

    private lateinit var presenter: BookTrackerPresenter
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookAdapter
    private lateinit var searchBookView: SearchView

    private lateinit var titleInput: EditText
    private lateinit var authorInput: EditText
    private lateinit var readInput: CheckBox
    private lateinit var shopNameTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_tracker)

        presenter = BookTrackerPresenter(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        shopNameTitle = findViewById(R.id.shopNameTitle)
        titleInput = findViewById(R.id.bookTitleInput)
        authorInput = findViewById(R.id.bookAuthorInput)
        readInput = findViewById(R.id.bookReadInput)

        // Safe call: Load shop title after views have been initialized!
        presenter.doSetupShopTitle()

        val addBookButton = findViewById<Button>(R.id.addBookButton)
        addBookButton.setOnClickListener {
            presenter.doAddBook(
                titleInput.text.toString().trim(),
                authorInput.text.toString().trim(),
                readInput.isChecked
            )
        }

        searchBookView = findViewById(R.id.searchBookView)
        searchBookView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                presenter.doSearch(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                presenter.doSearch(newText.orEmpty())
                return true
            }
        })

        val backButton = findViewById<Button>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        recyclerView = findViewById(R.id.booksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = BookAdapter(
            books = presenter.getBooks(),
            onReadToggle = { book -> presenter.doToggleRead(book) },
            onDelete = { book -> presenter.doDeleteBook(book) }
        )
        recyclerView.adapter = adapter

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_bookshops
        bottomNav.setOnItemSelectedListener { item -> presenter.doNavigate(item.itemId) }
    }

    override fun onResume() {
        super.onResume()
        presenter.doRefreshList()
    }

    fun showShopTitle(title: String) {
        shopNameTitle.text = title
    }

    fun showBooks(books: List<Book>) {
        adapter.updateBooks(books)
    }

    fun clearFormInputs() {
        titleInput.text.clear()
        authorInput.text.clear()
        readInput.isChecked = false
    }

    fun getSearchQuery(): String {
        return if (::searchBookView.isInitialized) searchBookView.query.toString() else ""
    }

    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}