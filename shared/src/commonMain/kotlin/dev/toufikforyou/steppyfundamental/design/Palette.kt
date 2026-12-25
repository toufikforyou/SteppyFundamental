package dev.toufikforyou.steppyfundamental.design

import dev.toufikforyou.steppyfundamental.store.Tone

data class Palette(
    val background: Long,
    val surface: Long,
    val raised: Long,
    val border: Long,
    val text: Long,
    val quiet: Long,
    val selected: Long,
    val onSelected: Long,
    val right: Long,
    val rightSoft: Long,
    val notYet: Long,
    val notYetSoft: Long,
    val banner: Long,
    val ahead: Long,
    val aheadTop: Long,
    val aheadText: Long,
    val doneTop: Long,
    val done: Long,
    val doneText: Long,
    val idleBar: Long,
    val rangeBar: Long,
    val code: Long,
) {
    companion object {
        val light = Palette(
            background = 0xFFF3F5FA,
            surface = 0xFFFFFFFF,
            raised = 0xFFD3DAEA,
            border = 0xFFC2CBE0,
            text = 0xFF10183A,
            quiet = 0xFF56607F,
            selected = 0xFF2447C9,
            onSelected = 0xFFFFFFFF,
            right = 0xFF0E7A50,
            rightSoft = 0xFFDDF5E8,
            notYet = 0xFFC9223C,
            notYetSoft = 0xFFFDE5E8,
            banner = 0xFF10183A,
            ahead = 0xFFD3DAEA,
            aheadTop = 0xFFC2CBE0,
            aheadText = 0xFF414B6B,
            doneTop = 0xFFB9ABF7,
            done = 0xFFCFC5FB,
            doneText = 0xFF10183A,
            idleBar = 0xFFC2CBE0,
            rangeBar = 0xFF8FA8FF,
            code = 0xFF0C1230,
        )

        val dark = Palette(
            background = 0xFF0C1230,
            surface = 0xFF182048,
            raised = 0xFF232D5E,
            border = 0xFF34407A,
            text = 0xFFF3F5FF,
            quiet = 0xFFA9B3D9,
            selected = 0xFF8FA8FF,
            onSelected = 0xFF10183A,
            right = 0xFF5ADBA0,
            rightSoft = 0xFF12382F,
            notYet = 0xFFFF8A9A,
            notYetSoft = 0xFF43192B,
            banner = 0xFF182048,
            ahead = 0xFF232D5E,
            aheadTop = 0xFF34407A,
            aheadText = 0xFFA9B3D9,
            doneTop = 0xFF574D9C,
            done = 0xFF3C3570,
            doneText = 0xFFE3DDFD,
            idleBar = 0xFFA9B3D9,
            rangeBar = 0xFF6E93F5,
            code = 0xFF080C22,
        )

        const val INK = 0xFF10183A
        const val PAPER = 0xFFFFFFFF
        const val ACTION = 0xFFFFB020
        const val ACTION_TOP = 0xFFFFD071
        const val PLACED = 0xFF3DBE88
        const val WRONG = 0xFFC9223C
        const val CODE_TEXT = 0xFFF3F5FF
        const val CODE_LINE = 0xFF2B3A86
        const val CODE_SLOT = 0xFF232D5E
        const val CODE_MISTAKE = 0xFF7A1B2E
        const val BANNER_QUIET = 0xFFC9D1F0

        val stages: List<Long> = listOf(0xFF4DB2F5, 0xFF2CC2B2, 0xFFA593F5, 0xFFF57AAE, 0xFFB8D43A)

        fun bar(tone: Tone, palette: Palette): Long = when (tone) {
            Tone.IDLE -> palette.idleBar
            Tone.RANGE -> palette.rangeBar
            Tone.ACTIVE -> ACTION
            Tone.DONE -> PLACED
            Tone.WRONG -> WRONG
        }
    }
}
