package com.tj.tjosforandroidwebapp.ui

import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.tj.tjosforandroidwebapp.R

class ErrorManager(
    private val errorContainer: LinearLayout,
    private val errorMessageTextView: TextView,
    private val retryButton: Button,
    private val swipeRefreshLayout: SwipeRefreshLayout,
    private val onRetryRequested: () -> Unit
) {
    init {
        retryButton.setOnClickListener {
            hideError()
            onRetryRequested()
        }
    }

    fun showError(message: String) {
        swipeRefreshLayout.isRefreshing = false
        swipeRefreshLayout.visibility = View.GONE
        errorMessageTextView.text = message
        errorContainer.visibility = View.VISIBLE
    }

    fun hideError() {
        errorContainer.visibility = View.GONE
        swipeRefreshLayout.visibility = View.VISIBLE
    }
}
