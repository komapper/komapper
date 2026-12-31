package org.komapper.core.dsl.query

import org.komapper.core.ThreadSafe

/**
 * Represents a container for an [EntityStore] instance.
 *
 * An [EntityStore] is also an [EntityStoreContext], so it can be passed directly as a context argument,
 * as in `context(store) { ... }`.
 */
@ThreadSafe
interface EntityStoreContext {
    val store: EntityStore
}

internal class EntityStoreContextImpl(
    override val store: EntityStore,
) : EntityStoreContext

/**
 * Converts [EntityStore] to [EntityStoreContext].
 */
fun EntityStore.asContext(): EntityStoreContext {
    return EntityStoreContextImpl(this)
}
