package compatibility.test

import org.komapper.annotation.KomapperAggregateRoot
import org.komapper.annotation.KomapperCreatedAt
import org.komapper.annotation.KomapperEmbedded
import org.komapper.annotation.KomapperEntity
import org.komapper.annotation.KomapperId
import org.komapper.annotation.KomapperOneToMany
import org.komapper.annotation.KomapperUpdatedAt
import org.komapper.annotation.KomapperVersion
import java.time.LocalDateTime

@KomapperEntity
@KomapperAggregateRoot("departments")
@KomapperOneToMany(Employee::class, navigator = "employees")
data class Department(
    @KomapperId
    val id: Int,
    val name: String,
)

@KomapperEntity
data class Employee(
    @KomapperId
    val id: Int,
    val name: String,
    val departmentId: Int,
    @KomapperEmbedded
    val address: Address,
    @KomapperVersion
    val version: Int = 0,
    @KomapperCreatedAt
    val createdAt: LocalDateTime = LocalDateTime.MIN,
    @KomapperUpdatedAt
    val updatedAt: LocalDateTime = LocalDateTime.MIN,
)

data class Address(val street: String, val city: String)
