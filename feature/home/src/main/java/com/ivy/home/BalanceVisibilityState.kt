package com.ivy.home

/**
 * Keeps the persisted privacy preference separate from the temporary reveal
 * used when a user taps the hidden balance on the dashboard.
 */
internal data class BalanceVisibilityState(
    val persistedHidden: Boolean,
    val temporarilyRevealed: Boolean,
) {
    val isHidden: Boolean
        get() = persistedHidden && !temporarilyRevealed
}

// A settings change is authoritative over a previous one-shot reveal.
internal fun BalanceVisibilityState.onPreferenceChanged(hidden: Boolean): BalanceVisibilityState =
    copy(
        persistedHidden = hidden,
        temporarilyRevealed = false
    )

internal fun BalanceVisibilityState.revealTemporarily(): BalanceVisibilityState =
    copy(temporarilyRevealed = true)

internal fun BalanceVisibilityState.onRevealExpired(): BalanceVisibilityState =
    copy(temporarilyRevealed = false)
