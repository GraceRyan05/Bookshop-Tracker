package org.setu.bookshoptracker.views.bookshop

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Bookshop
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.mappicker.MapPickerView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber

class BookshopView : AppCompatActivity() {

    private lateinit var presenter: BookshopPresenter
    private lateinit var nameInput: EditText
    private lateinit var addressInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var openingHoursInput: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var newBooksCheckbox: CheckBox
    private lateinit var usedBooksCheckbox: CheckBox
    private lateinit var bookshopImageView: ImageView
    private lateinit var selectImageButton: Button
    private lateinit var cameraPhotoButton: Button
    private lateinit var selectTimeButton: Button
    private lateinit var formTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit)

        presenter = BookshopPresenter(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        nameInput = findViewById(R.id.nameInput)
        addressInput = findViewById(R.id.addressInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        newBooksCheckbox = findViewById(R.id.newBooksCheckbox)
        usedBooksCheckbox = findViewById(R.id.usedBooksCheckbox)
        openingHoursInput = findViewById(R.id.openingHoursInput)
        selectTimeButton = findViewById(R.id.selectTimeButton)
        ratingBar = findViewById(R.id.ratingBar)
        formTitle = findViewById(R.id.formTitle)

        bookshopImageView = findViewById(R.id.bookshopImageView)
        selectImageButton = findViewById(R.id.selectImageButton)
        cameraPhotoButton = findViewById(R.id.cameraPhotoButton)

        selectTimeButton.setOnClickListener {
            showTimePicker()
        }

        selectImageButton.setOnClickListener {
            presenter.doSelectImage()
        }

        cameraPhotoButton.setOnClickListener {
            presenter.doTakePhoto()
        }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            presenter.doSetLocation()
        }

        val saveButton = findViewById<Button>(R.id.saveButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        if (presenter.edit) {
            formTitle.text = "Edit Bookshop"
        } else {
            formTitle.text = "Add Bookshop"
        }

        presenter.doLoadExistingBookshop()

        saveButton.setOnClickListener {
            val rating = ratingBar.rating.toDouble()
            presenter.doAddOrSave(
                nameInput.text.toString().trim(),
                addressInput.text.toString().trim(),
                descriptionInput.text.toString().trim(),
                newBooksCheckbox.isChecked,
                usedBooksCheckbox.isChecked,
                openingHoursInput.text.toString().trim(),
                rating
            )
        }

        cancelButton.setOnClickListener {
            presenter.doCancel()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_add

        bottomNav.setOnItemSelectedListener { item -> presenter.doNavigate(item.itemId) }
    }

    private fun showTimePicker() {
        val openPicker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(9)
            .setMinute(0)
            .setTitleText("Select Opening Time")
            .build()

        openPicker.addOnPositiveButtonClickListener {
            val openHour = String.format("%02d:%02d", openPicker.hour, openPicker.minute)

            val closePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(18)
                .setMinute(0)
                .setTitleText("Select Closing Time")
                .build()

            closePicker.addOnPositiveButtonClickListener {
                val closeHour = String.format("%02d:%02d", closePicker.hour, closePicker.minute)
                openingHoursInput.setText("$openHour - $closeHour")
            }

            closePicker.show(supportFragmentManager, "CLOSE_TIME_PICKER")
        }

        openPicker.show(supportFragmentManager, "OPEN_TIME_PICKER")
    }

    fun showBookshop(bookshop: Bookshop) {
        nameInput.setText(bookshop.name)
        addressInput.setText(bookshop.address)
        descriptionInput.setText(bookshop.description)

        newBooksCheckbox.isChecked = bookshop.sellsNewBooks
        usedBooksCheckbox.isChecked = bookshop.sellsUsedBooks

        openingHoursInput.setText(bookshop.openingHours)
        ratingBar.rating = bookshop.rating.toFloat()

        if (bookshop.imageUri != null) {
            try {
                updateImage(Uri.parse(bookshop.imageUri))
            } catch (_: Exception) {
                bookshopImageView.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            bookshopImageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    fun updateImage(uri: Uri) {
        bookshopImageView.setImageURI(uri)
    }

    fun showLocationMessage(lat: Double, lng: Double) {
        Toast.makeText(this, "Location set: $lat, $lng", Toast.LENGTH_SHORT).show()
    }

    fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}