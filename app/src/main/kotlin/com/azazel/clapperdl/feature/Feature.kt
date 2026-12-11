package com.azazel.clapperdl.feature

/** One independent part of the module. A feature whose hooks fail does not stop the others. */
interface Feature {
    val name: String

    /** Installs the hooks; throws if the classes or methods it needs are missing. */
    fun install(cl: ClassLoader)
}
