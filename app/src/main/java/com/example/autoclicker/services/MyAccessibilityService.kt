package com.example.autoclicker.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.autoclicker.Commons.Domain.Methods.StopAfterOptions
import com.example.autoclicker.Commons.Domain.Utils.ACTION_CLEAR_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.ACTION_CLOSE
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SAVE
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SETTING
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS
import com.example.autoclicker.Commons.Domain.Utils.GestureExecutor
import com.example.autoclicker.Commons.Domain.Utils.SERVICE_BUTTON_CLICK_KEY
import com.example.autoclicker.Commons.Domain.Utils.ServiceActionExecutor
import com.example.autoclicker.Commons.Domain.Utils.fontFamily
import com.example.autoclicker.Commons.Presentation.Components.SharedViewModel
import com.example.autoclicker.Commons.Presentation.Components.customOutlineShape
import com.example.autoclicker.Home.Domain.Methods.TimeUnitOption
import com.example.autoclicker.R
import com.example.autoclicker.Templates.Domain.Methods.ModeOption
import com.example.autoclicker.Templates.Domain.Methods.Template
import com.example.autoclicker.TransparentActivity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.koin.android.ext.android.inject
import java.util.function.BooleanSupplier
import kotlin.math.log

sealed class Action {
    data class Click(val x: Int, val y: Int) : Action()
    data class Swipe(val startX: Int, val startY: Int, val endX: Int, val endY: Int) : Action()
}

class MyAccessibilityService : AccessibilityService() {

    private val viewModel: SharedViewModel by inject()

    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private var isShowing = false
    private var params: WindowManager.LayoutParams? = null
    private val actions = mutableListOf<Action>()
    private val floatingClickViews = mutableListOf<View>()

    private var lastX = 0
    private var lastY = 0
    val customLifecycleOwner = CustomLifecycleOwner()

    private var serviceActionExecutor: ServiceActionExecutor? = null

    private var isPlay by mutableStateOf(false)

    private val receiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            Log.d("tag__", "onReceive: ${intent.action}")

            when(intent.action){
                ACTION_SHOW_FLOATING_VIEWS->{
                    showFloatingViews()
                    addAutoClickPoint()
                }
                ACTION_CLEAR_FLOATING_VIEWS->{
                    clearFloatingViews()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        when (event?.eventType) {
            AccessibilityEvent.TYPE_VIEW_CLICKED,
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> {
                clearFloatingViews()
            }
        }
    }

    override fun onInterrupt() {}

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onServiceConnected() {
        super.onServiceConnected()

        serviceActionExecutor = ServiceActionExecutor(this)

        val filter = IntentFilter().apply {
            addAction(ACTION_SHOW_FLOATING_VIEWS)
            addAction(ACTION_CLEAR_FLOATING_VIEWS)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            applicationContext.registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            applicationContext.registerReceiver(receiver, filter)
        }
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    fun showFloatingViews() {
        composeView = ComposeView(this).apply {
            if (customLifecycleOwner.lifecycle.currentState == Lifecycle.State.INITIALIZED) {
                customLifecycleOwner.performRestore(null)
                customLifecycleOwner.startLifecycle()
            }
            setViewTreeLifecycleOwner(customLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(customLifecycleOwner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)


            setContent {
                viewModel.getTemplate()
                var template by remember { mutableStateOf<Template?>(null) }

                LaunchedEffect(true) {
                    viewModel.selectedMode.collectLatest { selected ->
                        if (selected != null) {
                            template = selected
                        }
                    }
                }

                template?.let {

                    FloatingComposeView(
                        onClosed = {
                            val intent = Intent(context, TransparentActivity::class.java).apply {
                                putExtra(SERVICE_BUTTON_CLICK_KEY, ACTION_CLOSE)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        },
                        onAddClick = { addAutoClickPoint() },
                        onAddSwipe = { addSwipePoint() },
                        onPlayClick = {
                            isPlay = !isPlay
                            if (isPlay) startActions(template)
                        },
                        template,
                        onDrag = { dx, dy ->
                            val newX = (params?.x ?: 0) + dx
                            val newY = (params?.y ?: 0) + dy
                            updateFloatingViewPosition(newX, newY)
                        }
                    )
                }

            }

            setOnTouchListener(object : View.OnTouchListener {
                private var initialX = 0
                private var initialY = 0
                private var initialTouchX = 0f
                private var initialTouchY = 0f

                override fun onTouch(view: View?, event: MotionEvent?): Boolean {
                    if (event == null) return false

                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            initialX = params?.x ?: 0
                            initialY = params?.y ?: 0
                            initialTouchX = event.rawX
                            initialTouchY = event.rawY
                        }

                        MotionEvent.ACTION_MOVE -> {
                            val deltaX = (event.rawX - initialTouchX).toInt()
                            val deltaY = (event.rawY - initialTouchY).toInt()
                            updateFloatingViewPosition(initialX + deltaX, initialY + deltaY)
                        }
                    }
                    return true
                }
            })
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 300
        }

        windowManager.addView(composeView, params)
        isShowing = true
    }


    private fun performSwipe(
        startX: Int,
        startY: Int,
        endX: Int,
        endY: Int,
        callback: GestureResultCallback? = null
    ) {

        Log.w("check__", "${startX}  ${startY}  ${endX}  ${endY} ")
        val swipePath = Path().apply {
            moveTo(startX.toFloat(), startY.toFloat())
            lineTo(endX.toFloat(), endY.toFloat())
        }

        val duration = 300L // Duration of swipe in ms
        val stroke = GestureDescription.StrokeDescription(swipePath, 0, duration)
        val gestureBuilder = GestureDescription.Builder().addStroke(stroke)

        dispatchGesture(gestureBuilder.build(), callback ?: object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                super.onCompleted(gestureDescription)
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                super.onCancelled(gestureDescription)
            }
        }, null)
    }

    private fun updateFloatingViewPosition(x: Int, y: Int) {
        params?.apply {
            this.x = x
            this.y = y
            windowManager.updateViewLayout(composeView, this)
        }
    }

    private fun startActions(template: Template?) {
        CoroutineScope(Dispatchers.IO).launch {

            when (template?.StopAfter) {
                StopAfterOptions.NEVERSTOP.label -> {
                    while (isPlay) {
                        playActions(template, actions, isPlay)
                    }
                }

                StopAfterOptions.STOPAFTERTIME.label -> {
                    try {
                        withTimeout(template.duration) {
                            while (isPlay) {
                                playActions(template, actions, isPlay)
                            }
                        }

                        isPlay = false
                    } catch (e: TimeoutCancellationException) {
                        isPlay = false
                    }
                }

                StopAfterOptions.CYClE.label -> {

                    Log.d("cycle__", "startActions: ${template.cycle}")
                    repeat(template.cycle) {
                        playActions(template, actions, isPlay)
                    }

                    isPlay = false
                }
            }


        }
    }


    private suspend fun playActions(template: Template?, actions: List<Action>, isPlay: Boolean) {


        val multiplier = when (template?.unit) {
            TimeUnitOption.MILLISECOND.label -> 1L
            TimeUnitOption.SECOND.label -> 1000L
            TimeUnitOption.MINUTE.label -> 60_000L
            else -> 1L // fallback for unknown units
        }

        val interval = (template?.timestamp ?: 0L) * multiplier
        Log.d("time__", "playActions: $interval")

        for (action in actions) {
            if (!isPlay) break

            when (action) {
                is Action.Click -> {
                    performClick(action.x, action.y)
                    delay( interval)
                }

                is Action.Swipe -> {
                    val swipeCompleted = CompletableDeferred<Unit>()

                    performSwipe(
                        action.startX, action.startY, action.endX, action.endY,
                        object : GestureResultCallback() {
                            override fun onCompleted(gestureDescription: GestureDescription?) {
                                swipeCompleted.complete(Unit)
                            }

                            override fun onCancelled(gestureDescription: GestureDescription?) {
                                swipeCompleted.complete(Unit)
                            }
                        }
                    )

                    swipeCompleted.await()
                    delay(interval)
                }
            }
        }


    }

    private var currentGesture: GestureDescription? = null
    private var isGestureInProgress = false

    fun performClick(x: Int, y: Int, callback: (Boolean) -> Unit = {}) {
        if (isGestureInProgress) {
            Log.w("Gesture", "Previous gesture still in progress")
            callback(false)
            return
        }

        val clickPath = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val stroke = GestureDescription.StrokeDescription(clickPath, 0, 100)
        val gestureBuilder = GestureDescription.Builder().addStroke(stroke)
        val gesture = gestureBuilder.build()

        isGestureInProgress = true
        currentGesture = gesture

        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                super.onCompleted(gestureDescription)
                isGestureInProgress = false
                currentGesture = null
                callback(true)
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                super.onCancelled(gestureDescription)
                Log.e("Gesture", "Gesture was cancelled!")
                isGestureInProgress = false
                currentGesture = null
                callback(false)
                // Don't automatically stop playback here - let the caller decide
            }
        }, null)
    }




    private fun clearFloatingViews() {
        if (::composeView.isInitialized && composeView.isAttachedToWindow) {
            windowManager.removeView(composeView)
        }
        floatingClickViews.forEach {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        floatingClickViews.clear()
        actions.clear()
        isShowing = false
    }

    private fun addAutoClickPoint() {
        val pointIndex = actions.filterIsInstance<Action.Click>().size
        val newComposeView = createClickPointView(pointIndex + 1)

        val newParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100 + (pointIndex * 50)
            y = 100 + (pointIndex * 50)
        }

        windowManager.addView(newComposeView, newParams)
        actions.add(Action.Click(newParams.x, newParams.y))
        floatingClickViews.add(newComposeView)
        setupClickTouchListener(newComposeView, newParams, pointIndex)
    }

    private fun addSwipePoint() {

        val startX = 200
        val startY = 200
        val endX = 400
        val endY = 400

        val swipeIndex = actions.filterIsInstance<Action.Swipe>().size

        val startView = createSwipeHandleView("S${swipeIndex + 1}")
        val endView = createSwipeHandleView("E${swipeIndex + 1}")
        val lineView = SwipeLineView(this)

        val startParams = createLayoutParams(startX, startY)
        val endParams = createLayoutParams(endX, endY)
        val lineParams = createLayoutParams(0, 0).apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.MATCH_PARENT
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }

        windowManager.addView(lineView, lineParams)
        windowManager.addView(startView, startParams)
        windowManager.addView(endView, endParams)

        floatingClickViews.addAll(listOf(startView, endView, lineView))

        // Calculate center positions
        val startCenterX = startParams.x
        val startCenterY = startParams.y
        val endCenterX = endParams.x
        val endCenterY = endParams.y

        // Initial line draw using center positions
        lineView.updateLine(startCenterX, startCenterY, endCenterX, endCenterY)

        val swipeAction = Action.Swipe(startCenterX, startCenterY, endCenterX, endCenterY)
        actions.add(swipeAction)

        setupSwipeHandleTouch(
            startView,
            startParams,
            lineView,
            endParams,
            swipeIndex,
            isStart = true
        )
        setupSwipeHandleTouch(
            endView,
            endParams,
            lineView,
            startParams,
            swipeIndex,
            isStart = false
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSwipeHandleTouch(
        view: View,
        params: WindowManager.LayoutParams,
        lineView: SwipeLineView,
        otherParams: WindowManager.LayoutParams,
        swipeIndex: Int,
        isStart: Boolean
    ) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(view, params)

                    // Calculate center positions
                    val thisCenterX = params.x
                    val thisCenterY = params.y
                    val otherCenterX = otherParams.x
                    val otherCenterY = otherParams.y

                    // Update line
                    if (isStart) {
                        lineView.updateLine(thisCenterX, thisCenterY, otherCenterX, otherCenterY)
                    } else {
                        lineView.updateLine(otherCenterX, otherCenterY, thisCenterX, thisCenterY)
                    }

                    // Update swipe action in the actions list
                    val swipeActions = actions.filterIsInstance<Action.Swipe>()
                    if (swipeIndex < swipeActions.size) {
                        val swipe = swipeActions[swipeIndex]
                        val newSwipe = if (isStart) {
                            Action.Swipe(thisCenterX, thisCenterY, otherCenterX, otherCenterY)
                        } else {
                            Action.Swipe(otherCenterX, otherCenterY, thisCenterX, thisCenterY)
                        }

                        val indexInMainList = actions.indexOfFirst { it == swipe }
                        if (indexInMainList != -1) {
                            actions[indexInMainList] = newSwipe
                        }
                    }
                    true
                }

                else -> false
            }
        }
    }


    private fun createLayoutParams(x: Int, y: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
    }


    private fun createSwipeHandleView(label: String): ComposeView {
        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(customLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(customLifecycleOwner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, Color.Red, CircleShape)
                        .background(Color.Red.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    private fun createClickPointView(index: Int): ComposeView {
        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(customLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(customLifecycleOwner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                FloatingAutoClickView(index, isPlay)
            }
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun setupClickTouchListener(
        view: View,
        params: WindowManager.LayoutParams,
        index: Int
    ) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            if (!isPlay) { // <-- only allow interaction when state is false
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(view, params)

                        // Update the corresponding click action
                        val clickActions = actions.filterIsInstance<Action.Click>()
                        if (index < clickActions.size) {
                            actions[actions.indexOf(clickActions[index])] =
                                Action.Click(params.x + 20, params.y + 20)
                        }
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        lastX = params.x
                        lastY = params.y
                        true
                    }

                    else -> false
                }
            } else {
                false // Ignore touch when isStateActive is true
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        clearFloatingViews()
        applicationContext.unregisterReceiver(receiver)
    }
}

@Composable
fun FloatingComposeView(
    onClosed: () -> Unit,
    onAddClick: () -> Unit,
    onAddSwipe: () -> Unit,
    onPlayClick: () -> Unit,
    template: Template?,
    onDrag: (dx: Int, dy: Int) -> Unit
) {
    var playState by remember { mutableStateOf(false) }
    var lastPosition by remember { mutableStateOf(Offset.Zero) }

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> lastPosition = offset },
                    onDrag = { change, dragAmount ->
                        onDrag(dragAmount.x.toInt(), dragAmount.y.toInt())
                        change.consume()
                    },
                )
            }
            .clip(RoundedCornerShape(120.dp))
            .background(Color.White)
            .customOutlineShape(100)

    ) {
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = {
                playState = !playState
                onPlayClick()
            }) {
                Icon(
                    painter = painterResource(if (playState) R.drawable.ic_puase else R.drawable.ic_play),
                    contentDescription = "Play"
                )
            }

            Log.d("test___", "FloatingComposeView: ${template}")

            if (template?.mode != ModeOption.SINGLE.label) {
//                Spacer(modifier = Modifier.height(8.dp))
                IconButton(

                    onClick = { onAddClick() }) {
                    Icon(

                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = "Add"
                    )
                }
            }

//            Spacer(modifier = Modifier.height(8.dp))

            IconButton(onClick = {
                val intent = Intent(context, TransparentActivity::class.java).apply {
                    putExtra(SERVICE_BUTTON_CLICK_KEY, ACTION_SAVE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_save),
                    contentDescription = "Save"
                )
            }

//            Spacer(modifier = Modifier.height(8.dp))

            IconButton(onClick = {
                val intent = Intent(context, TransparentActivity::class.java).apply {
                    putExtra(SERVICE_BUTTON_CLICK_KEY, ACTION_SETTING)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_setting),
                    contentDescription = "Settings"
                )
            }

            if (template?.mode != ModeOption.SINGLE.label) {
                IconButton(onClick = { onAddSwipe() }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_swipe),
                        contentDescription = "Swipe"
                    )
                }
            }

//            Spacer(modifier = Modifier.height(8.dp))

            IconButton(onClick = { onClosed() }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Close"
                )
            }
        }
    }
}


@Composable
fun FloatingAutoClickView(index: Int, enabled: Boolean) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            .then(
                if (enabled) Modifier.pointerInput(Unit) {

                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent()
                        }
                    }
                } else Modifier
            )
            .alpha(if (!enabled) 1f else 0.4f), // Dim view when disabled
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = index.toString(),
            fontFamily = fontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}


class SwipeLineView(context: Context) : View(context) {
    private var startX = 0f
    private var startY = 0f
    private var endX = 0f
    private var endY = 0f

    // Handle radius in pixels (20dp converted to px)
    private val handleRadiusPx = 20.dp.toPx(context)

    private val paint = Paint().apply {
        color = Color.Red.copy(alpha = 0.2f).toArgb()
        strokeWidth = 40.dp.toPx(context)
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawLine(startX, startY, endX, endY, paint)
    }

    fun updateLine(startX: Int, startY: Int, endX: Int, endY: Int) {
        this.startX = startX + handleRadiusPx
        this.startY = startY + handleRadiusPx
        this.endX = endX + handleRadiusPx
        this.endY = endY + handleRadiusPx
        invalidate()
    }
}


fun Dp.toPx(context: Context): Float {
    return this.value * context.resources.displayMetrics.density
}
