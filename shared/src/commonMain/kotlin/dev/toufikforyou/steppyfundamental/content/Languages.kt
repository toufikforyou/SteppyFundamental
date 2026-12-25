package dev.toufikforyou.steppyfundamental.content

object Languages {
    val all: List<CodeLanguage> = listOf(CodeLanguage("Python", Support.FULL)) +
        listOf("JavaScript", "C++", "Java", "Kotlin").map { CodeLanguage(it, Support.READ) } +
        listOf("C", "C#", "Go", "Rust", "Swift", "PHP", "Ruby", "TypeScript", "Scala", "R", "Haskell", "Lua", "Pascal", "Perl", "SQL", "Bash", "Elixir", "OCaml", "Fortran").map { CodeLanguage(it, Support.LATER) }

    fun find(name: String): CodeLanguage = all.firstOrNull { it.name == name } ?: all.first()
}
