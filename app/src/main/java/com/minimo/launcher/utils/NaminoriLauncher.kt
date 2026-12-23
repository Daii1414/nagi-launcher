package com.minimo.launcher.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import timber.log.Timber

/** Naminori app package name, as installed from naminori.fun. */
const val NAMINORI_PACKAGE = "fun.naminori.app"

/** Opens the Naminori app; opens its site when the app is not installed. */
fun Context.openNaminori() {
    val intent = packageManager.getLaunchIntentForPackage(NAMINORI_PACKAGE)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    } ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://naminori.fun")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        startActivity(intent)
    } catch (exception: Exception) {
        Timber.e(exception)
    }
}
