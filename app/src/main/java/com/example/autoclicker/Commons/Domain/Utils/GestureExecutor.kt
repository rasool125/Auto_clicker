package com.example.autoclicker.Commons.Domain.Utils


import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.GestureResultCallback
import android.accessibilityservice.GestureDescription
import android.content.ContentValues.TAG
import android.util.Log
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

internal class GestureExecutor  {

    private var resultCallback: GestureResultCallback? = null
    private var currentContinuation: Continuation<Boolean>? = null

    private var completedGestures: Long = 0L
    private var cancelledGestures: Long = 0L
    private var errorGestures: Long = 0L


    fun reset() {
        completedGestures = 0L
        cancelledGestures = 0L
        errorGestures = 0L

        resultCallback = null
        currentContinuation = null
    }

    suspend fun dispatchGesture(service: AccessibilityService, gesture: GestureDescription): Boolean {
        if (currentContinuation != null) {
            Log.w(TAG, "Previous gesture result is not available yet, clearing listener to avoid stale events")
            resultCallback = null
            currentContinuation = null
        }

        resultCallback = resultCallback ?: newGestureResultCallback()
        return suspendCoroutine { continuation ->
            currentContinuation = continuation

            try {
                service.dispatchGesture(gesture, resultCallback, null)
            } catch (rEx: RuntimeException) {
                Log.w(TAG, "System is not responsive, the user might be spamming gesture too quickly", rEx)
                errorGestures++
                resumeExecution(gestureError = true)
            }
        }
    }

    private fun resumeExecution(gestureError: Boolean) {
        currentContinuation?.let { continuation ->
            currentContinuation = null

            try {
                continuation.resume(!gestureError)
            } catch (isEx: IllegalStateException) {
                Log.w(TAG, "Continuation have already been resumed. Did the same event got two results ?")
            }
        } ?: Log.w(TAG, "Can't resume continuation. Did the same event got two results ?")
    }

    private fun newGestureResultCallback() = object : GestureResultCallback() {
        override fun onCompleted(gestureDescription: GestureDescription?) {
            completedGestures++
            resumeExecution(gestureError = false)
        }

        override fun onCancelled(gestureDescription: GestureDescription?) {
            cancelledGestures++
            resumeExecution(gestureError = false)
        }
    }




}