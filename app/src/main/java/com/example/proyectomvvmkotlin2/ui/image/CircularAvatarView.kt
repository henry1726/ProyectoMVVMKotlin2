package com.example.proyectomvvmkotlin2.ui.image

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.proyectomvvmkotlin2.R

class CircularAvatarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr){

    // Configuración de colores por defecto
    private var bgColor: Int = Color.parseColor("#E8F5E9") // Verde claro por defecto
    private var textColor: Int = Color.parseColor("#4CAF50") // Verde fuerte por defecto
    private var placeholderResId: Int = R.drawable.ic_placeholder // Asegúrate de tener este drawable

    private var initialsToDraw: String? = null
    private var isDrawingInitials = false

    // Herramientas de dibujo (Pinceles)
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    init {
        // Requisito 1.8: Obtener valores desde el XML
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.CircularAvatarView)
            bgColor = typedArray.getColor(R.styleable.CircularAvatarView_avatarBackgroundColor, bgColor)
            textColor = typedArray.getColor(R.styleable.CircularAvatarView_avatarTextColor, textColor)
            placeholderResId = typedArray.getResourceId(R.styleable.CircularAvatarView_avatarPlaceholder, placeholderResId)
            typedArray.recycle()
        }
        updatePaints()
    }

    // Requisito 1.6 y 1.7: Métodos para actualizar dinámicamente desde Kotlin
    fun setAvatarBackgroundColor(color: Int) {
        bgColor = color
        updatePaints()
        invalidate()
    }

    fun setAvatarTextColor(color: Int) {
        textColor = color
        updatePaints()
        invalidate()
    }

    fun setAvatarPlaceholder(resId: Int) {
        placeholderResId = resId
    }

    private fun updatePaints() {
        backgroundPaint.color = bgColor
        textPaint.color = textColor
    }

    /**
     * Función principal para cargar el avatar.
     */
    fun loadAvatar(url: String?, name: String?) {
        val initials = extractInitials(name)

        if (!url.isNullOrBlank()) {
            // Intentar cargar la imagen con Glide
            Glide.with(context)
                .load(url)
                .circleCrop()
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>, // Quita el "?" si el IDE lo sugiere
                        isFirstResource: Boolean
                    ): Boolean {
                        applyFallback(initials)
                        return true
                    }

                    override fun onResourceReady(
                        resource: Drawable, // Quita el "?" aquí también
                        model: Any,
                        target: Target<Drawable>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        isDrawingInitials = false
                        return false
                    }
                })
                .into(this)
        } else {
            // URL vacía, ir directo al fallback
            applyFallback(initials)
        }
    }

    private fun applyFallback(initials: String?) {
        post {
            if (initials != null) {
                // Caso: Dibujar iniciales
                isDrawingInitials = true
                initialsToDraw = initials
                setImageDrawable(null) // Limpiamos cualquier imagen previa
                invalidate() // Forzamos el onDraw
            } else {
                // Caso Requisito 1.2 y 1.4: Mostrar placeholder
                isDrawingInitials = false
                Glide.with(context)
                    .load(placeholderResId)
                    .circleCrop()
                    .into(this)
            }
        }
    }

    /**
     * Lógica para extraer iniciales según los requisitos.
     */
    private fun extractInitials(text: String?): String? {
        if (text.isNullOrBlank()) return null

        val words = text.trim().split("\\s+".toRegex())
        if (words.isEmpty()) return null

        val firstWord = words[0]

        // Requisito 1.4: Si comienza con número o carácter no alfabético -> null (Placeholder)
        if (!firstWord[0].isLetter()) return null

        // Requisito 1.5: Mayúsculas
        var result = firstWord[0].uppercaseChar().toString()

        // Requisito 1.3 y considerar solo las primeras dos palabras
        if (words.size > 1) {
            val secondWord = words[1]
            if (secondWord.isNotEmpty() && secondWord[0].isLetter()) {
                result += secondWord[0].uppercaseChar().toString()
            }
        }

        return result
    }

    override fun onDraw(canvas: Canvas) {
        if (isDrawingInitials && initialsToDraw != null) {
            val cx = width / 2f
            val cy = height / 2f
            val radius = cx.coerceAtMost(cy)

            // Dibujar círculo de fondo
            canvas.drawCircle(cx, cy, radius, backgroundPaint)

            // Ajustar tamaño del texto en base al radio
            textPaint.textSize = radius * 0.8f

            // Centrar el texto verticalmente
            val textBounds = Rect()
            textPaint.getTextBounds(initialsToDraw, 0, initialsToDraw!!.length, textBounds)
            val textY = cy + textBounds.height() / 2f - textBounds.bottom

            // Dibujar iniciales
            canvas.drawText(initialsToDraw!!, cx, textY, textPaint)
        } else {
            // Dejar que el ImageView (con Glide) dibuje la imagen o el placeholder
            super.onDraw(canvas)
        }
    }
}