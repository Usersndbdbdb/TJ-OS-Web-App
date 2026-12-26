package com.tj.tjosforandroidwebapp.ui

import android.view.View
import android.widget.ProgressBar
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class LoadingManager(
    private val progressBar: ProgressBar,
    private val swipeRefreshLayout: SwipeRefreshLayout
) {
    fun showLoading(progress: Int) {
        if (progress in 1..99) {
            progressBar.visibility = View.VISIBLE
            progressBar.progress = progress
        } else {
            hideLoading()
        }
    }

    fun hideLoading() {
        progressBar.visibility = View.GONE
        swipeRefreshLayout.isRefreshing = false
    }
}
