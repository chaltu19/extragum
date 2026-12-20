package com.example.extragum

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.extragum.databinding.ActivitySummaryBinding

// Second Activity: shows every value from the form.
class SummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the order from the Intent (same pattern as the notes)
        val order = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_ORDER, GumOrder::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_ORDER)
        }
        if (order == null) {
            finish()
            return
        }

        binding.tvName.text = getString(R.string.summary_name, order.name)
        binding.tvPhone.text = getString(R.string.summary_phone, order.phone)
        binding.tvFlavor.text = getString(R.string.summary_flavor, order.flavor)
        binding.tvPack.text = getString(R.string.summary_pack, order.packSize)
        binding.tvExtras.text = getString(R.string.summary_extras, order.extras)
        binding.tvDelivery.text = getString(
            R.string.summary_delivery,
            if (order.homeDelivery) getString(R.string.value_yes) else getString(R.string.value_no)
        )
        binding.tvDateSummary.text = getString(R.string.summary_date, order.deliveryDate)
        binding.tvNotes.text = getString(R.string.summary_notes, order.notes)
        binding.tvBasket.text = order.basket

        if (order.photoUri != null) {
            binding.imgPhoto.setImageURI(Uri.parse(order.photoUri))
        } else {
            binding.imgPhoto.visibility = View.GONE
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    companion object {
        const val EXTRA_ORDER = "extra_order"
    }
}
