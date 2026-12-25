package dev.toufikforyou.steppyfundamental.store

fun interface Subscription {
    fun cancel()
}

abstract class Store<S : Any>(initial: S) {
    private val watchers = mutableListOf<(S) -> Unit>()

    var state: S = initial
        private set

    fun watch(watcher: (S) -> Unit): Subscription {
        watchers += watcher
        watcher(state)
        return Subscription { watchers -= watcher }
    }

    protected fun update(change: S.() -> S) {
        val next = state.change()
        if (next == state) return
        state = next
        watchers.toList().forEach { it(next) }
    }
}
