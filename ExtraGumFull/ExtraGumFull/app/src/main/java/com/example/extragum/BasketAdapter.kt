package com.example.extragum

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.example.extragum.databinding.ItemBasketBinding

// Custom BaseAdapter for the basket ListView.
// "items" holds flavor numbers (0 = Mint, 1 = Strawberry ...), so the names
// are read from strings.xml and change when the language changes.
class BasketAdapter(
    private val context: Context,
    private val items: List<Int>
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: ViewHolder
        val view: View

        if (convertView == null) {
            // First time: create the row and remember its views in a ViewHolder
            val binding = ItemBasketBinding.inflate(LayoutInflater.from(context), parent, false)
            holder = ViewHolder(binding)
            view = binding.root
            view.tag = holder
        } else {
            // Reuse an old row (this is what makes scrolling fast)
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        val flavors = context.resources.getStringArray(R.array.flavors)
        holder.binding.tvItem.text = flavors[items[position]]
        return view
    }

    class ViewHolder(val binding: ItemBasketBinding)
}
