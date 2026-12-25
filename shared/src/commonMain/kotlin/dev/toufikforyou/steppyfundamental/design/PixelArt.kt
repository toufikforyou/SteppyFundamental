package dev.toufikforyou.steppyfundamental.design

data class Pixel(val x: Int, val y: Int, val width: Int, val color: Long)

interface PixelArt {
    val columns: Int
    val rows: Int
    val pixels: List<Pixel>
}

internal class Drawing(art: String) : PixelArt {
    private val lines = art.trimIndent().lines()

    override val columns: Int = lines.first().length
    override val rows: Int = lines.size
    override val pixels: List<Pixel> = lines.flatMapIndexed(::runs)

    private fun runs(y: Int, line: String): List<Pixel> {
        val found = mutableListOf<Pixel>()
        var x = 0
        while (x < line.length) {
            val start = x
            while (x < line.length && line[x] == line[start]) x++
            INK[line[start]]?.let { found += Pixel(start, y, x - start, it) }
        }
        return found
    }

    private companion object {
        val INK = mapOf(
            'K' to 0xFF10183A,
            'B' to 0xFF6E93F5,
            'S' to 0xFF4A6AD0,
            'O' to 0xFFFF7A2F,
            'W' to 0xFFDCE6FF,
            'Y' to 0xFFFFFFFF,
            'R' to 0xFFF0619A,
        )
    }
}
