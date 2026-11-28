package com.nibras.scan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.nibras.scan.tools.Ui
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.SettingsManager

/** First-run tour of what makes Nibras Scan different. */
class OnboardingActivity : AppCompatActivity() {

    private data class Slide(val icon: String, val color: Int, val title: Int, val body: Int)

    private val slides = listOf(
        Slide("✦", R.color.nibras_bright_blue, R.string.onb_welcome_title, R.string.onb_welcome_body),
        Slide("ض", R.color.mode_ocr, R.string.onb_ocr_title, R.string.onb_ocr_body),
        Slide("📖", R.color.mode_book, R.string.onb_book_title, R.string.onb_book_body),
        Slide("⇄", R.color.mode_translate, R.string.onb_translate_title, R.string.onb_translate_body),
        Slide("🧾", R.color.mode_receipt, R.string.onb_receipt_title, R.string.onb_receipt_body),
        Slide("🪪", R.color.mode_id, R.string.onb_id_title, R.string.onb_id_body),
        Slide("🔒", R.color.icon_green, R.string.onb_private_title, R.string.onb_private_body)
    )

    private lateinit var pager: ViewPager2
    private lateinit var dots: LinearLayout
    private lateinit var next: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.nibras_dark_navy))
        }
        setContentView(root)
        InsetsUtil.apply(root)

        val skip = TextView(this).apply {
            setText(R.string.btn_skip); setTextColor(ContextCompat.getColor(context, R.color.gray_medium)); textSize = 15f
            setPadding(dp(20), dp(16), dp(20), dp(8)); gravity = Gravity.END
            setOnClickListener { finishTour() }
        }
        root.addView(skip, LinearLayout.LayoutParams(-1, -2))

        pager = ViewPager2(this)
        pager.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun getItemCount() = slides.size
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                object : RecyclerView.ViewHolder(FrameLayout(parent.context).apply {
                    layoutParams = ViewGroup.LayoutParams(-1, -1)
                }) {}
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val frame = holder.itemView as FrameLayout
                frame.removeAllViews()
                frame.addView(slideView(slides[position]), FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
            }
        }
        root.addView(pager, LinearLayout.LayoutParams(-1, 0, 1f))

        dots = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        root.addView(dots, LinearLayout.LayoutParams(-1, dp(24)))
        next = Ui.primaryButton(this, getString(R.string.onb_next)) {
            if (pager.currentItem < slides.size - 1) pager.currentItem = pager.currentItem + 1 else finishTour()
        }
        root.addView(next, LinearLayout.LayoutParams(-1, dp(52)).apply { setMargins(dp(24), dp(12), dp(24), dp(24)) })
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = updateDots(position)
        })
        updateDots(0)
    }

    private fun dp(v: Int) = Ui.dp(this, v)

    private fun slideView(s: Slide): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(32), 0, dp(32), 0) }
        col.addView(TextView(this).apply {
            text = s.icon; textSize = 46f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(ContextCompat.getColor(context, s.color)) }
        }, LinearLayout.LayoutParams(dp(128), dp(128)))
        col.addView(TextView(this).apply {
            setText(s.title); textSize = 24f; setTypeface(typeface, Typeface.BOLD); setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28) })
        col.addView(TextView(this).apply {
            setText(s.body); textSize = 15.5f; setTextColor(ContextCompat.getColor(context, R.color.nibras_cyan_glow)); gravity = Gravity.CENTER
            setLineSpacing(0f, 1.25f); alpha = 0.92f
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        return col
    }

    private fun updateDots(pos: Int) {
        dots.removeAllViews()
        slides.indices.forEach { i ->
            dots.addView(View(this).apply {
                background = GradientDrawable().apply {
                    cornerRadius = dp(4).toFloat()
                    setColor(if (i == pos) ContextCompat.getColor(context, R.color.nibras_bright_blue) else Color.argb(90, 255, 255, 255))
                }
            }, LinearLayout.LayoutParams(if (i == pos) dp(22) else dp(8), dp(8)).apply { marginStart = dp(4); marginEnd = dp(4) })
        }
        next.text = getString(if (pos == slides.size - 1) R.string.onb_start else R.string.onb_next)
    }

    private fun finishTour() {
        SettingsManager.setOnboardingDone(this)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
