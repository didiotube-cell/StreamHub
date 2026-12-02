package br.com.streamhub

import android.graphics.Color
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load

class Card(val title: String, val poster: String, val kind: Int, val data: Any)

class Row(val title: String, val cards: List<Card>, val wide: Boolean)

class CardAdapter(
    private val cards: List<Card>,
    private val wide: Boolean,
    private val click: (Card) -> Unit
) : RecyclerView.Adapter<CardAdapter.VH>() {

    class VH(val root: FrameLayout, val img: ImageView, val label: TextView) : RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val c = parent.context
        val w = Ui.dp(c, if (wide) 190f else 128f)
        val h = Ui.dp(c, if (wide) 107f else 192f)
        val m = Ui.dp(c, 5f)
        val root = FrameLayout(c)
        root.layoutParams = RecyclerView.LayoutParams(w, h).apply { setMargins(m, m, m, m) }
        root.isFocusable = true
        root.isClickable = true
        root.background = Ui.rect(c, Ui.CARD, 8f)
        root.foreground = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), Ui.rect(c, Color.TRANSPARENT, 8f, Ui.ACC))
            addState(intArrayOf(), Ui.rect(c, Color.TRANSPARENT, 8f))
        }
        val img = ImageView(c)
        img.scaleType = if (wide) ImageView.ScaleType.FIT_CENTER else ImageView.ScaleType.CENTER_CROP
        if (wide) img.setPadding(m * 2, m * 2, m * 2, m * 4)
        root.addView(img, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
        val label = TextView(c)
        label.setTextColor(Color.WHITE)
        label.textSize = 12f
        label.maxLines = 2
        label.setBackgroundColor(0xAA000000.toInt())
        label.setPadding(m, m, m, m)
        root.addView(label, FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.BOTTOM))
        root.setOnFocusChangeListener { v, f ->
            v.animate().scaleX(if (f) 1.07f else 1f).scaleY(if (f) 1.07f else 1f).setDuration(120).start()
        }
        return VH(root, img, label)
    }

    override fun onBindViewHolder(h: VH, i: Int) {
        val cd = cards[i]
        h.label.text = cd.title
        if (cd.poster.isNotEmpty()) h.img.load(cd.poster) { crossfade(true) } else h.img.setImageDrawable(null)
        h.root.setOnClickListener { click(cd) }
    }

    override fun getItemCount() = cards.size
}

class RowsAdapter(
    private val hero: Card?,
    private val rows: List<Row>,
    private val click: (Card) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    class RowVH(val root: LinearLayout, val title: TextView, val list: RecyclerView) : RecyclerView.ViewHolder(root)
    class HeroVH(val root: FrameLayout, val img: ImageView, val title: TextView, val play: TextView) : RecyclerView.ViewHolder(root)

    private val off get() = if (hero != null) 1 else 0

    override fun getItemViewType(position: Int) = if (hero != null && position == 0) 0 else 1

    override fun getItemCount() = rows.size + off

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val c = parent.context
        if (viewType == 0) {
            val hgt = (c.resources.displayMetrics.heightPixels * 0.36f).toInt()
            val root = FrameLayout(c)
            root.layoutParams = RecyclerView.LayoutParams(Ui.MATCH, hgt)
            val img = ImageView(c)
            img.scaleType = ImageView.ScaleType.CENTER_CROP
            root.addView(img, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
            val shade = View(c)
            shade.setBackgroundColor(0x99000000.toInt())
            root.addView(shade, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
            val col = LinearLayout(c)
            col.orientation = LinearLayout.VERTICAL
            col.setPadding(Ui.dp(c, 20f), 0, Ui.dp(c, 20f), Ui.dp(c, 16f))
            val title = Ui.text(c, "", 28f, true, Color.WHITE)
            title.maxLines = 2
            col.addView(title)
            val play = Ui.btn(c, "Assistir") { }
            col.addView(play, LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP).apply { topMargin = Ui.dp(c, 10f) })
            root.addView(col, FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.BOTTOM))
            return HeroVH(root, img, title, play)
        }
        val root = LinearLayout(c)
        root.orientation = LinearLayout.VERTICAL
        root.layoutParams = RecyclerView.LayoutParams(Ui.MATCH, Ui.WRAP)
        root.clipChildren = false
        val title = Ui.text(c, "", 18f, true, Color.WHITE)
        title.setPadding(Ui.dp(c, 16f), Ui.dp(c, 14f), Ui.dp(c, 16f), Ui.dp(c, 4f))
        root.addView(title)
        val list = RecyclerView(c)
        list.layoutManager = LinearLayoutManager(c, LinearLayoutManager.HORIZONTAL, false)
        list.clipChildren = false
        list.clipToPadding = false
        list.setPadding(Ui.dp(c, 11f), Ui.dp(c, 6f), Ui.dp(c, 11f), Ui.dp(c, 6f))
        root.addView(list, LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP))
        return RowVH(root, title, list)
    }

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, position: Int) {
        if (h is HeroVH && hero != null) {
            h.title.text = hero.title
            if (hero.poster.isNotEmpty()) h.img.load(hero.poster) { crossfade(true) } else h.img.setImageDrawable(null)
            h.play.setOnClickListener { click(hero) }
            h.root.setOnClickListener { click(hero) }
        } else if (h is RowVH) {
            val r = rows[position - off]
            h.title.text = r.title
            h.list.adapter = CardAdapter(r.cards, r.wide, click)
        }
    }
}
