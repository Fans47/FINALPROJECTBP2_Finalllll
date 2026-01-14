package com.example.finalprojectbp.ui.custom

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import com.google.android.material.bottomnavigation.BottomNavigationView

class CurvedBottomNavigationView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : BottomNavigationView(context, attrs, defStyleAttr) {

    private var path: Path = Path()
    private var paint: Paint = Paint()

    // Configuration
    private val curveRadius = dpToPx(38f) // Radius of the curve
    private val curveDepth = dpToPx(24f)  // How deep the curve goes

    // Control points for cubic bezier
    private val firstCurveStartPoint = PointF()
    private val firstCurveEndPoint = PointF()
    private val firstCurveControlPoint1 = PointF()
    private val firstCurveControlPoint2 = PointF()

    private val secondCurveStartPoint = PointF()
    private val secondCurveEndPoint = PointF()
    private val secondCurveControlPoint1 = PointF()
    private val secondCurveControlPoint2 = PointF()

    private var navigationBarWidth: Int = 0
    private var navigationBarHeight: Int = 0

    init {
        paint.style = Paint.Style.FILL_AND_STROKE
        paint.color = Color.WHITE // The background color of the bar
        setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        navigationBarWidth = w
        navigationBarHeight = h
    }

    override fun onDraw(canvas: Canvas) {
        // Find selected item index
        val menu = menu
        if (menu.size() == 0) return

        var selectedIndex = 0
        for (i in 0 until menu.size()) {
            if (menu.getItem(i).isChecked) {
                selectedIndex = i
                break
            }
        }

        // Calculate center X for the curve
        val count = menu.size()
        val itemWidth = navigationBarWidth / count
        val cellCenterX = (selectedIndex * itemWidth) + (itemWidth / 2f)

        // Reset path
        path.reset()
        
        // Start from top-left
        path.moveTo(0f, 0f)
        
        // Draw line to the start of the curve
        // The curve starts at center - radius
        path.lineTo(cellCenterX - curveRadius, 0f)

        // Curve Calculation
        // We want a dip.
        // Start: (center - radius, 0)
        // End: (center, depth)
        
        firstCurveStartPoint.set(cellCenterX - curveRadius, 0f)
        firstCurveEndPoint.set(cellCenterX, curveDepth)
        
        firstCurveControlPoint1.set(firstCurveStartPoint.x + (curveRadius / 2), firstCurveStartPoint.y)
        firstCurveControlPoint2.set(firstCurveEndPoint.x - (curveRadius / 2), firstCurveEndPoint.y)

        path.cubicTo(
            firstCurveControlPoint1.x, firstCurveControlPoint1.y,
            firstCurveControlPoint2.x, firstCurveControlPoint2.y,
            firstCurveEndPoint.x, firstCurveEndPoint.y
        )

        secondCurveStartPoint.set(firstCurveEndPoint.x, firstCurveEndPoint.y)
        secondCurveEndPoint.set(cellCenterX + curveRadius, 0f)
        
        secondCurveControlPoint1.set(secondCurveStartPoint.x + (curveRadius / 2), secondCurveStartPoint.y)
        secondCurveControlPoint2.set(secondCurveEndPoint.x - (curveRadius / 2), secondCurveEndPoint.y)

        path.cubicTo(
            secondCurveControlPoint1.x, secondCurveControlPoint1.y,
            secondCurveControlPoint2.x, secondCurveControlPoint2.y,
            secondCurveEndPoint.x, secondCurveEndPoint.y
        )

        // Continue to top-right
        path.lineTo(navigationBarWidth.toFloat(), 0f)
        // Down to bottom-right
        path.lineTo(navigationBarWidth.toFloat(), navigationBarHeight.toFloat())
        // Left to bottom-left
        path.lineTo(0f, navigationBarHeight.toFloat())
        // Close
        path.close()

        canvas.drawPath(path, paint)
        
        super.onDraw(canvas)
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}