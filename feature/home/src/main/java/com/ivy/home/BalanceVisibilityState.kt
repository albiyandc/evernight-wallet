package com.ivy.home

/**
 * Keeps the persisted privacy preference separate from the temporary reveal
 * used when a user taps the hidden balance on the dashboard.
 */
internal data class BalanceVisibilityState(
    val persistedHidden: Boolean,
    val temporarilyRevealed: Boolean = false,
) {
    val isHidden: Boolean
        get() = persistedHidden && !temporarilyRevealed

    fun onPreferenceChanged(hidden: Boolean): BalanceVisibilityState =
        copy(
            persistedHidden = hidden,
            // A Settings change is authoritative over a previous one-shot
            // reveal. This prevents a newly enabled privacy preference from
            // leaving the balance visible until the reveal timer expires.
            temporarilyRevealed = false
        )

    fun revealTemporarily(): BalanceVisibilityState =
        copy(temporarilyRevealed = true)

    fun onRevealExpired(): BalanceVisibilityState =
        copy(temporarilyRevealed = false)
}
