package com.ivy.legacy.utils

import timber.log.Timber

fun sendToCrashlytics(
    msg: String
) {
    DeveloperException(msg).sendToCrashlytics(msg)
}

fun Exception.sendToCrashlytics(
    clarification: String? = null
) {
    clarification?.let {
        logToCrashlytics("Log: $it")
    }
    Timber.e(this, "Evernight Wallet local error: ${clarification ?: message.orEmpty()}")
}

fun logToCrashlytics(msg: String) {
    Timber.d("Evernight Wallet local log: $msg")
}

class DeveloperException(msg: String) : Exception(msg)
