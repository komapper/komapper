package org.komapper.core.dsl.context

import org.komapper.core.ThreadSafe
import org.komapper.core.dsl.expression.WhereDeclaration
import org.komapper.core.dsl.options.WhereOptions

@ThreadSafe
interface WhereProvider {
    val options: WhereOptions
    fun getCompositeWhere(): WhereDeclaration = {}

    /**
     * Returns the where declarations that are combined with the AND operator.
     *
     * Each declaration is treated as a group.
     * An OR operator in one declaration does not change the meaning of the other declarations.
     */
    fun getWhereDeclarations(): List<WhereDeclaration> = listOf(getCompositeWhere())
}
