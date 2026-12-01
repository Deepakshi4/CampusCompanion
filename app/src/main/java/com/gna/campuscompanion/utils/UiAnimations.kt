package com.gna.campuscompanion.utils

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.gna.campuscompanion.R

data class CategoryBadgeStyle(
    val textColor: Int,
    val bgColor: Int,
    val accentColor: Int
)

object UiAnimations {

    /**
     * Adds subtle tactile press-down scale feedback without interfering with click listeners.
     */
    @SuppressLint("ClickableViewAccessibility")
    fun applyPressScale(vararg views: View, scaleDown: Float = 0.96f) {
        for (view in views) {
            view.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        v.animate()
                            .scaleX(scaleDown)
                            .scaleY(scaleDown)
                            .setDuration(90L)
                            .setInterpolator(DecelerateInterpolator())
                            .start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(140L)
                            .setInterpolator(DecelerateInterpolator())
                            .start()
                    }
                }
                false
            }
        }
    }

    /**
     * Smoothly animates an integer metric counter from 0 to [target].
     */
    fun animateCounter(textView: TextView, target: Int, durationMs: Long = 500L) {
        val current = textView.text.toString().toIntOrNull() ?: 0
        if (current == target) {
            textView.text = target.toString()
            return
        }
        ValueAnimator.ofInt(current, target).apply {
            duration = durationMs
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                textView.text = (anim.animatedValue as Int).toString()
            }
            start()
        }
    }

    /**
     * Subtle entrance animation for dashboard hero/section cards.
     */
    fun fadeSlideIn(view: View, delayMs: Long = 0L, offsetY: Float = 24f) {
        view.alpha = 0f
        view.translationY = offsetY
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delayMs)
            .setDuration(320L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    /**
     * Maps announcement/event categories to distinct semantic pill & accent colors.
     */
    fun getCategoryStyle(view: View, category: String, isUrgent: Boolean = false): CategoryBadgeStyle {
        val ctx = view.context
        if (isUrgent || category.equals("Urgent", ignoreCase = true)) {
            return CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.status_urgent),
                bgColor = ContextCompat.getColor(ctx, R.color.status_urgent_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.status_urgent)
            )
        }
        return when (category.lowercase()) {
            "examination", "exam" -> CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.tag_exam),
                bgColor = ContextCompat.getColor(ctx, R.color.tag_exam_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.tag_exam)
            )
            "placement", "career" -> CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.tag_placement),
                bgColor = ContextCompat.getColor(ctx, R.color.tag_placement_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.tag_placement)
            )
            "events", "cultural", "festival" -> CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.tag_events_dark),
                bgColor = ContextCompat.getColor(ctx, R.color.tag_events_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.tag_events)
            )
            "academic", "workshop" -> CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.tag_academic),
                bgColor = ContextCompat.getColor(ctx, R.color.tag_academic_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.tag_academic)
            )
            else -> CategoryBadgeStyle(
                textColor = ContextCompat.getColor(ctx, R.color.brand_accent_dark),
                bgColor = ContextCompat.getColor(ctx, R.color.brand_accent_tint),
                accentColor = ContextCompat.getColor(ctx, R.color.brand_accent)
            )
        }
    }

    fun applyCategoryPill(pill: TextView, category: String, isUrgent: Boolean = false): CategoryBadgeStyle {
        val style = getCategoryStyle(pill, category, isUrgent)
        pill.setTextColor(style.textColor)
        pill.backgroundTintList = ColorStateList.valueOf(style.bgColor)
        return style
    }

    fun extractInitials(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "G"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }
}
