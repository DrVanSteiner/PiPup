package nl.rogro82.pipup

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.net.Uri
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebView
import android.widget.*
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

// TODO: convert dimensions from px to dp

@SuppressLint("ViewConstructor")
sealed class PopupView(context: Context, val popup: PopupProps) : LinearLayout(context) {

    // called with the button id when the user selects one of the popup buttons
    var onButton: ((String) -> Unit)? = null

    private var mFirstButton: View? = null

    open fun create() {
        inflate(context, R.layout.popup,this)

        layoutParams = LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        ).apply {
            orientation = VERTICAL
        }

        minimumWidth = dp(320f)
        setPadding(dp(28f), dp(22f), dp(28f), dp(22f))

        val title = findViewById<TextView>(R.id.popup_title)
        val message = findViewById<TextView>(R.id.popup_message)
        val frame = findViewById<FrameLayout>(R.id.popup_frame)

        if(popup.media == null) {
            removeView(frame)
        }

        if(popup.title.isNullOrEmpty()) {
            removeView(title)
        } else {
            title.text = popup.title
            title.textSize = popup.titleSize
            title.setTextColor(Color.parseColor(popup.titleColor))
        }

        if(popup.message.isNullOrEmpty()) {
            removeView(message)
        } else {
            message.text = popup.message
            message.textSize = popup.messageSize
            message.setTextColor(Color.parseColor(popup.messageColor))
            message.setLineSpacing(0f, 1.15f)
            if (!popup.title.isNullOrEmpty()) {
                (message.layoutParams as ViewGroup.MarginLayoutParams).topMargin = dp(6f)
            }
        }

        // rounded card with a soft shadow

        background = GradientDrawable().apply {
            setColor(Color.parseColor(popup.backgroundColor))
            cornerRadius = dp(popup.cornerRadius).toFloat()
        }
        elevation = dp(8f).toFloat()
        clipToOutline = popup.cornerRadius > 0

        addButtons()
        addIcon()
    }

    // moves the content into a column and puts the icon to its left
    private fun addIcon() {
        val icon = popup.icon
        if (icon.isNullOrEmpty()) {
            return
        }

        val size = dp(popup.iconSize)
        val iconView: View = when {
            icon.startsWith("http://") || icon.startsWith("https://") -> ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                Glide.with(context).load(Uri.parse(icon)).into(this)
            }
            else -> TextView(context).apply {
                text = icon
                // an emoji fills about 80 % of the text size
                setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.8f)
                gravity = Gravity.CENTER
                includeFontPadding = false
            }
        }

        val content = LinearLayout(context).apply {
            orientation = VERTICAL
        }
        while (childCount > 0) {
            val child = getChildAt(0)
            removeViewAt(0)
            content.addView(child)
        }

        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL

        addView(iconView, LayoutParams(size, size).apply {
            marginEnd = dp(20f)
        })
        addView(content, LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun addButtons() {
        val buttons = popup.buttons
        if (buttons.isNullOrEmpty()) {
            return
        }

        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            setPadding(0, dp(20f), 0, 0)
        }

        buttons.forEach { button ->
            val view = TextView(context).apply {
                text = button.label ?: button.id
                textSize = popup.messageSize
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(dp(24f), dp(10f), dp(24f), dp(10f))
                isFocusable = true
                isClickable = true
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), roundedRect(Color.parseColor(popup.buttonColor)))
                    addState(intArrayOf(), roundedRect(Color.parseColor(BUTTON_COLOR)))
                }
                setOnClickListener { onButton?.invoke(button.id) }

                // the selected button grows a little, so it is easy to see from the couch
                setOnFocusChangeListener { v, hasFocus ->
                    val scale = if (hasFocus) 1.08f else 1f
                    v.animate().scaleX(scale).scaleY(scale).setDuration(120).start()
                }
            }

            row.addView(view, LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(12f)
            })

            if (mFirstButton == null) {
                mFirstButton = view
            }
        }

        addView(row, LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

    private fun roundedRect(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(8f).toFloat()
    }

    // give the remote focus to the first button, so OK answers right away
    fun focusFirstButton() {
        mFirstButton?.requestFocus()
    }

    open fun destroy() {}

    private class Default(context: Context, popup: PopupProps) : PopupView(context, popup) {
        init { create() }
    }

    private class Video(context: Context, popup: PopupProps, val media: PopupProps.Media.Video): PopupView(context, popup) {
        private lateinit var mVideoView: VideoView

        init { create() }

        override fun create() {
            super.create()

            visibility = View.INVISIBLE

            val frame = findViewById<FrameLayout>(R.id.popup_frame)

            mVideoView = VideoView(context).apply {
                setVideoURI(Uri.parse(media.uri))
                setOnPreparedListener {
                    it.setOnVideoSizeChangedListener { _, _, _ ->

                        // resize video and show popup view

                        layoutParams = FrameLayout.LayoutParams(media.width, WindowManager.LayoutParams.WRAP_CONTENT).apply {
                            gravity = Gravity.CENTER
                        }

                        this@Video.visibility = View.VISIBLE
                    }
                }

                start()
            }

            frame.addView(mVideoView, FrameLayout.LayoutParams(1, 1))
        }

        override fun destroy() {
            try {
                if(mVideoView.isPlaying) {
                    mVideoView.stopPlayback()
                }
            } catch(e: Throwable) {}
        }
    }

    private class Image(context: Context, popup: PopupProps, val media: PopupProps.Media.Image): PopupView(context, popup) {
        init { create() }

        override fun create() {
            super.create()

            val frame = findViewById<FrameLayout>(R.id.popup_frame)

            try {
                val imageView = ImageView(context)

                val layoutParams =
                    FrameLayout.LayoutParams(media.width, WindowManager.LayoutParams.WRAP_CONTENT).apply {
                        gravity = Gravity.CENTER
                    }

                frame.addView(imageView, layoutParams)

                Glide.with(context)
                    .load(Uri.parse(media.uri))
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(imageView)

            } catch(e: Throwable) {
                removeView(frame)
            }
        }
    }

    private class Bitmap(context: Context, popup: PopupProps, val media: PopupProps.Media.Bitmap): PopupView(context, popup) {
        var mImageView: ImageView? = null

        init { create() }

        override fun create() {
            super.create()

            val frame = findViewById<FrameLayout>(R.id.popup_frame)
            mImageView = ImageView(context).apply {
                setImageBitmap(media.image)
            }

            val scaledHeight = ((media.width.toFloat() / media.image.width) * media.image.height).toInt()
            val layoutParams =
                FrameLayout.LayoutParams(media.width, scaledHeight).apply {
                    gravity = Gravity.CENTER
                }

            frame.addView(mImageView, layoutParams)
        }

        override fun destroy() {
            try {
                mImageView?.setImageDrawable(null)
                media.image.recycle()
            } catch(e: Throwable) {}
        }
    }

    private class Web(context: Context, popup: PopupProps, val media: PopupProps.Media.Web): PopupView(context, popup) {
        init { create() }

        override fun create() {
            super.create()

            val frame = findViewById<FrameLayout>(R.id.popup_frame)
            val webView = WebView(context).apply {
                with(settings) {
                    loadWithOverviewMode = true
                    useWideViewPort = true
                }
                loadUrl(media.uri)
            }

            val layoutParams = FrameLayout.LayoutParams(
                media.width,
                media.height
            ).apply {
                gravity = Gravity.CENTER
            }

            frame.addView(webView, layoutParams)
        }
    }

    companion object {
        const val LOG_TAG = "PopupView"
        const val BUTTON_COLOR = "#33FFFFFF"

        fun build(context: Context, popup: PopupProps): PopupView
        {
            return when (popup.media) {
                is PopupProps.Media.Web -> Web(context, popup, popup.media)
                is PopupProps.Media.Video -> Video(context, popup, popup.media)
                is PopupProps.Media.Image -> Image(context, popup, popup.media)
                is PopupProps.Media.Bitmap -> Bitmap(context, popup, popup.media)
                else -> Default(context, popup)
            }
        }
    }
}