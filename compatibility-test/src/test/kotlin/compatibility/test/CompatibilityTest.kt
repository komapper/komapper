package compatibility.test

import org.komapper.core.dsl.Meta
import org.komapper.core.dsl.QueryDsl
import org.komapper.jdbc.JdbcDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class CompatibilityTest {
    @Test
    fun test() {
        val db = JdbcDatabase("jdbc:h2:mem:example;DB_CLOSE_DELAY=-1")
        val d = Meta.department
        val e = Meta.employee
        val store = db.withTransaction {
            db.runQuery { QueryDsl.create(d, e) }
            db.runQuery { QueryDsl.insert(d).single(Department(1, "Sales")) }
            db.runQuery { QueryDsl.insert(e).single(Employee(1, "Alice", 1, Address("Street 1", "City 1"))) }
            db.runQuery {
                QueryDsl.from(d).innerJoin(e) { d.id eq e.departmentId }.includeAll()
            }
        }
        // The generated functions with a context parameter require Kotlin 2.4
        val employees = context(store) { departments().flatMap { it.employees() } }
        assertEquals(listOf("Alice" to "City 1"), employees.map { it.name to it.address.city })
    }
}
