package com.example.extragum

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.ActionMode
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.widget.AbsListView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.extragum.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    // View Binding: "binding" gives access to every view in activity_main.xml
    private lateinit var binding: ActivityMainBinding

    private val basket = ArrayList<Int>()          // flavor numbers in the basket
    private lateinit var basketAdapter: BasketAdapter
    private var photoUri: String? = null           // the chosen photo
    private var year = -1                          // chosen delivery date
    private var month = -1
    private var day = -1

    // ---------------------------------------------------------------
    // IMAGE PICKER - NEW WAY (Activity Result API)
    // Registered once here. The result arrives in the { } block.
    // ---------------------------------------------------------------
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                photoUri = uri.toString()
                showPhoto()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Spinner: the flavors come from strings.xml, so they follow the language
        val spinnerAdapter = ArrayAdapter.createFromResource(
            this, R.array.flavors, android.R.layout.simple_spinner_item
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFlavor.adapter = spinnerAdapter

        // ListView + Adapter
        basketAdapter = BasketAdapter(this, basket)
        binding.listBasket.adapter = basketAdapter
        binding.listBasket.emptyView = binding.tvEmpty
        setupActionMode()

        // Let the list scroll inside the ScrollView
        binding.listBasket.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(event.action != MotionEvent.ACTION_UP)
            false
        }

        // Put back the data after rotation or language change
        if (savedInstanceState != null) {
            restoreState(savedInstanceState)
        }

        // Click listeners
        binding.btnPickOld.setOnClickListener { pickImageOldWay() }
        binding.btnPickNew.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnDate.setOnClickListener { showDatePicker() }
        binding.btnAdd.setOnClickListener { addFlavor(1) }
        binding.btnPopup.setOnClickListener { showPopupMenu(it) }
        binding.btnSubmit.setOnClickListener { submitOrder() }

        registerForContextMenu(binding.imgWrapper)   // for the Floating Context Menu

        showPhoto()
        showDate()
    }

    // ---------------------------------------------------------------
    // ROTATION: save and restore (onSaveInstanceState, notes 2.4.2)
    // ---------------------------------------------------------------
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("name", binding.etName.text.toString())
        outState.putString("phone", binding.etPhone.text.toString())
        outState.putInt("flavor", binding.spinnerFlavor.selectedItemPosition)
        outState.putInt("pack", binding.rgPack.checkedRadioButtonId)
        outState.putBoolean("sugarFree", binding.cbSugarFree.isChecked)
        outState.putBoolean("strong", binding.cbExtraStrong.isChecked)
        outState.putBoolean("gift", binding.cbGiftWrap.isChecked)
        outState.putBoolean("delivery", binding.switchDelivery.isChecked)
        outState.putString("notes", binding.etNotes.text.toString())
        outState.putString("photo", photoUri)
        outState.putInt("year", year)
        outState.putInt("month", month)
        outState.putInt("day", day)
        outState.putIntegerArrayList("basket", basket)
    }

    private fun restoreState(state: Bundle) {
        binding.etName.setText(state.getString("name"))
        binding.etPhone.setText(state.getString("phone"))
        binding.spinnerFlavor.setSelection(state.getInt("flavor"))
        binding.rgPack.check(state.getInt("pack"))
        binding.cbSugarFree.isChecked = state.getBoolean("sugarFree")
        binding.cbExtraStrong.isChecked = state.getBoolean("strong")
        binding.cbGiftWrap.isChecked = state.getBoolean("gift")
        binding.switchDelivery.isChecked = state.getBoolean("delivery")
        binding.etNotes.setText(state.getString("notes"))
        photoUri = state.getString("photo")
        year = state.getInt("year")
        month = state.getInt("month")
        day = state.getInt("day")
        state.getIntegerArrayList("basket")?.let {
            basket.clear()
            basket.addAll(it)
            basketAdapter.notifyDataSetChanged()
        }
    }

    // ---------------------------------------------------------------
    // IMAGE PICKER - OLD WAY (startActivityForResult)
    // You choose a request code (1001), start the Activity, and the
    // answer comes back in onActivityResult() below.
    // ---------------------------------------------------------------
    private fun pickImageOldWay() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PICK_IMAGE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                photoUri = uri.toString()
                showPhoto()
            }
        }
    }

    private fun showPhoto() {
        val saved = photoUri
        if (saved == null) {
            binding.imgWrapper.scaleType = ImageView.ScaleType.CENTER_INSIDE
            binding.imgWrapper.setImageResource(android.R.drawable.ic_menu_gallery)
        } else {
            binding.imgWrapper.scaleType = ImageView.ScaleType.CENTER_CROP
            binding.imgWrapper.setImageURI(Uri.parse(saved))
        }
    }

    // ---------------------------------------------------------------
    // DATE PICKER DIALOG
    // ---------------------------------------------------------------
    private fun showDatePicker() {
        val today = Calendar.getInstance()
        val y = if (year >= 0) year else today.get(Calendar.YEAR)
        val m = if (month >= 0) month else today.get(Calendar.MONTH)
        val d = if (day >= 0) day else today.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(this, { _, pickedYear, pickedMonth, pickedDay ->
            year = pickedYear
            month = pickedMonth
            day = pickedDay
            showDate()
        }, y, m, d)
        dialog.show()
    }

    private fun dateText(): String =
        if (year < 0) getString(R.string.date_none) else "$day/${month + 1}/$year"

    private fun showDate() {
        binding.tvDate.text =
            if (year < 0) getString(R.string.date_none)
            else getString(R.string.date_chosen, dateText())
    }

    // ---------------------------------------------------------------
    // BASKET
    // ---------------------------------------------------------------
    private fun addFlavor(times: Int) {
        val index = binding.spinnerFlavor.selectedItemPosition
        repeat(times) { basket.add(index) }
        basketAdapter.notifyDataSetChanged()
        val name = resources.getStringArray(R.array.flavors)[index]
        Toast.makeText(this, getString(R.string.toast_added, name), Toast.LENGTH_SHORT).show()
    }

    // CONTEXTUAL ACTION BAR (bonus): long-press a row to select rows and delete them
    private fun setupActionMode() {
        binding.listBasket.choiceMode = ListView.CHOICE_MODE_MULTIPLE_MODAL
        binding.listBasket.setMultiChoiceModeListener(object : AbsListView.MultiChoiceModeListener {

            override fun onItemCheckedStateChanged(
                mode: ActionMode, position: Int, id: Long, checked: Boolean
            ) {
                mode.title = getString(R.string.cab_title, binding.listBasket.checkedItemCount)
            }

            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                mode.menuInflater.inflate(R.menu.menu_basket_cab, menu)
                return true
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                if (item.itemId == R.id.action_delete_selected) {
                    // find which rows are selected
                    val checked = binding.listBasket.checkedItemPositions
                    val toDelete = ArrayList<Int>()
                    for (i in 0 until checked.size()) {
                        if (checked.valueAt(i)) toDelete.add(checked.keyAt(i))
                    }
                    // delete from the end so the other positions stay correct
                    toDelete.sortDescending()
                    for (position in toDelete) basket.removeAt(position)
                    basketAdapter.notifyDataSetChanged()
                    mode.finish()
                    return true
                }
                return false
            }

            override fun onDestroyActionMode(mode: ActionMode) {}
        })
    }

    // ---------------------------------------------------------------
    // POPUP MENU (opens from the three-dot button)
    // ---------------------------------------------------------------
    private fun showPopupMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.menu_basket_popup, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_add_twice -> {
                    addFlavor(2)
                    true
                }
                R.id.action_clear_basket -> {
                    basket.clear()
                    basketAdapter.notifyDataSetChanged()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    // ---------------------------------------------------------------
    // OPTIONS MENU (top bar)
    // ---------------------------------------------------------------
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_language -> {
                changeLanguage()
                true
            }
            R.id.action_about -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_msg)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ---------------------------------------------------------------
    // FLOATING CONTEXT MENU (long-press the photo)
    // ---------------------------------------------------------------
    override fun onCreateContextMenu(
        menu: ContextMenu?,
        v: View?,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menu?.setHeaderTitle(R.string.label_photo)
        menuInflater.inflate(R.menu.menu_photo_context, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_change_photo -> {
                pickImageLauncher.launch("image/*")
                true
            }
            R.id.action_remove_photo -> {
                photoUri = null
                showPhoto()
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    // ---------------------------------------------------------------
    // LANGUAGE SWITCH (English <-> Amharic) while the app is running
    // Android recreates the Activity, and our saved state brings the data back.
    // ---------------------------------------------------------------
    private fun changeLanguage() {
        val current = resources.configuration.locales[0].language
        val next = if (current == "am") "en" else "am"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }

    // ---------------------------------------------------------------
    // SUBMIT: send the data to SummaryActivity
    // ---------------------------------------------------------------
    private fun submitOrder() {
        val name = binding.etName.text.toString().trim()
        if (name.isEmpty()) {
            binding.etName.error = getString(R.string.msg_name_required)
            return
        }

        val packSize = when (binding.rgPack.checkedRadioButtonId) {
            R.id.rbPack10 -> 10
            R.id.rbPack20 -> 20
            else -> 5
        }

        val extras = ArrayList<String>()
        if (binding.cbSugarFree.isChecked) extras.add(getString(R.string.extra_sugar_free))
        if (binding.cbExtraStrong.isChecked) extras.add(getString(R.string.extra_strong))
        if (binding.cbGiftWrap.isChecked) extras.add(getString(R.string.extra_gift))
        val extrasText =
            if (extras.isEmpty()) getString(R.string.value_none) else extras.joinToString(", ")

        // turn the basket numbers into flavor names
        val flavorNames = resources.getStringArray(R.array.flavors)
        val basketText =
            if (basket.isEmpty()) getString(R.string.value_none)
            else basket.joinToString("\n") { "• " + flavorNames[it] }

        val order = GumOrder(
            name = name,
            phone = binding.etPhone.text.toString().trim(),
            flavor = binding.spinnerFlavor.selectedItem.toString(),
            packSize = packSize,
            extras = extrasText,
            homeDelivery = binding.switchDelivery.isChecked,
            deliveryDate = dateText(),
            notes = binding.etNotes.text.toString().trim(),
            photoUri = photoUri,
            basket = basketText
        )

        val intent = Intent(this, SummaryActivity::class.java)
        intent.putExtra(SummaryActivity.EXTRA_ORDER, order)

        // Give the second Activity permission to read the chosen photo
        photoUri?.let {
            intent.data = Uri.parse(it)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(intent)
    }

    companion object {
        private const val REQUEST_PICK_IMAGE = 1001
    }
}
