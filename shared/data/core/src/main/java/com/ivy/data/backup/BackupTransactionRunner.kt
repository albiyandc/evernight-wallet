package com.ivy.data.backup

/**
 * Runs the database part of a backup restore as one transaction.
 *
 * The abstraction keeps the restore use case unit-testable while the Android
 * binding delegates to Room's transaction support.
 */
fun interface BackupTransactionRunner {
    suspend fun run(block: suspend () -> Unit)
}
