package org.setu.bookshoptracker.views.bookshop

import android.app.Activity.RESULT_OK
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import org.setu.bookshoptracker.AppData
import org.setu.bookshoptracker.R
import org.setu.bookshoptracker.main.Bookshop
import org.setu.bookshoptracker.views.allbooks.AllBooksView
import org.setu.bookshoptracker.views.bookshoplist.BookshopListView
import org.setu.bookshoptracker.views.mainmenu.MainMenuView
import org.setu.bookshoptracker.views.mappicker.MapPickerView
import org.setu.bookshoptracker.views.settings.SettingsView
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class BookshopPresenter(private val view: BookshopView) {

    var bookshop = Bookshop()
    var edit = false
    private var selectedImageUri: Uri? = null

    private lateinit var imagePickerLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var cameraLauncher: ActivityResultLauncher<Void?>
    private lateinit var mapPickerLauncher: ActivityResultLauncher<Intent>

    init {
        registerLaunchers()

        if (view.intent.hasExtra("id")) {
            val editingId = view.intent.getLongExtra("id", -1L)
            if (editingId != -1L) {
                edit = true
                val found = AppData.bookshops.findOne(editingId)
                if (found != null) {
                    bookshop = found.copy()
                }
            }
        }
    }

    fun doLoadExistingBookshop() {
        if (edit) {
            view.showBookshop(bookshop)
            Timber.i("Presenter: Loaded existing bookshop id=${bookshop.id}")
        }
    }

    private fun registerLaunchers() {
        imagePickerLauncher = view.registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                try {
                    view.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                }
                selectedImageUri = uri
                bookshop.imageUri = uri.toString()
                view.updateImage(uri)
                Timber.i("Presenter: Selected Image URI=$uri")
            }
        }

        cameraLauncher = view.registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap: Bitmap? ->
            if (bitmap != null) {
                val uri = saveBitmap(bitmap)
                if (uri != null) {
                    selectedImageUri = uri
                    bookshop.imageUri = uri.toString()
                    view.updateImage(uri)
                    Timber.i("Presenter: Camera photo saved URI=$uri")
                }
            }
        }

        mapPickerLauncher = view.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                if (data != null) {
                    bookshop.lat = data.getDoubleExtra("latitude", bookshop.lat)
                    bookshop.lng = data.getDoubleExtra("longitude", bookshop.lng)
                    view.showLocationMessage(bookshop.lat, bookshop.lng)
                    Timber.i("Presenter: Location updated lat=${bookshop.lat}, lng=${bookshop.lng}")
                }
            }
        }
    }

    fun doTakePhoto() {
        try {
            cameraLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            view.showError("No camera app available")
        }
    }

    private fun saveBitmap(bitmap: Bitmap): Uri? {
        return try {
            val dir = File(view.filesDir, "images").apply { mkdirs() }
            val file = File(dir, "bookshop_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            Uri.fromFile(file)
        } catch (e: IOException) {
            Timber.e("Error saving photo: ${e.message}")
            view.showError("Could not save photo")
            null
        }
    }

    fun doAddOrSave(
        name: String,
        address: String,
        description: String,
        sellsNew: Boolean,
        sellsUsed: Boolean,
        openingHours: String,
        rating: Double
    ) {
        bookshop.name = name
        bookshop.address = address
        bookshop.description = description
        bookshop.sellsNewBooks = sellsNew
        bookshop.sellsUsedBooks = sellsUsed
        bookshop.openingHours = openingHours
        bookshop.rating = rating

        try {
            if (edit) {
                AppData.bookshops.update(bookshop)
                Timber.i("Presenter: Updated bookshop id=${bookshop.id}")
            } else {
                AppData.bookshops.create(bookshop)
                Timber.i("Presenter: Created bookshop name=${bookshop.name}")
            }
            view.finish()
        } catch (e: IllegalArgumentException) {
            view.showError(e.message ?: "Please check values entered.")
        }
    }

    fun doCancel() {
        view.finish()
    }

    fun doSelectImage() {
        imagePickerLauncher.launch(arrayOf("image/*"))
    }

    fun doSetLocation() {
        val intent = Intent(view, MapPickerView::class.java)
        intent.putExtra("latitude", bookshop.lat)
        intent.putExtra("longitude", bookshop.lng)
        intent.putExtra("title", bookshop.name.ifEmpty { "Bookshop Location" })
        mapPickerLauncher.launch(intent)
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
            R.id.nav_add -> true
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