package com.doremiao.app.domain.model

enum class NotationSystem(val displayName: String, val example: String) {
    SOLFEGE("Solfeggio italiano", "Do Re Mi Fa Sol La Si"),
    LETTER("Notazione anglosassone", "C D E F G A B")
}

enum class NoteName(
    val diatonicIndex: Int,
    val solfegeLabel: String,
    val letterLabel: String,
    val assetKey: String,
    val colorHex: Long
) {
    DO(0, "Do", "C", "c", 0xFFE85D75),
    RE(1, "Re", "D", "d", 0xFFFF8A3D),
    MI(2, "Mi", "E", "e", 0xFFF2B705),
    FA(3, "Fa", "F", "f", 0xFF38B67A),
    SOL(4, "Sol", "G", "g", 0xFF2EC4B6),
    LA(5, "La", "A", "a", 0xFF4C8BF5),
    SI(6, "Si", "B", "b", 0xFF9B6BFF);

    fun label(system: NotationSystem): String = when (system) {
        NotationSystem.SOLFEGE -> solfegeLabel
        NotationSystem.LETTER -> letterLabel
    }

    companion object {
        val ordered: List<NoteName> = entries.toList()
    }
}

data class Pitch(
    val noteName: NoteName,
    val octave: Int
) : Comparable<Pitch> {
    val id: String = "${noteName.letterLabel}$octave"
    val assetFileName: String = "${noteName.assetKey}$octave.mp3"

    /** Absolute diatonic index (C0 = 0). */
    val diatonicStep: Int = octave * 7 + noteName.diatonicIndex

    /**
     * Half-staff-space offset relative to E4 (bottom line of Treble clef = 0).
     * Even numbers lie on lines (0=E4, 2=G4, 4=B4, 6=D5, 8=F5).
     * Odd numbers lie in spaces (1=F4, 3=A4, 5=C5, 7=E5).
     * Ledger lines appear at <= -2 (C4 = -2) and >= 10 (A5 = 10).
     */
    val staffStepFromE4: Int = diatonicStep - E4_DIATONIC_STEP

    /** Standard engraving rule: stem points up below middle line (B4 = 4), down on B4 and above. */
    val stemUp: Boolean = staffStepFromE4 < 4

    /** Even staff steps requiring ledger lines for this pitch. */
    val ledgerLineSteps: List<Int>
        get() = when {
            staffStepFromE4 <= -2 -> {
                val steps = mutableListOf<Int>()
                var s = -2
                while (s >= staffStepFromE4) {
                    steps.add(s)
                    s -= 2
                }
                steps
            }
            staffStepFromE4 >= 10 -> {
                val steps = mutableListOf<Int>()
                var s = 10
                while (s <= staffStepFromE4) {
                    steps.add(s)
                    s += 2
                }
                steps
            }
            else -> emptyList()
        }

    fun labelWithOctave(system: NotationSystem): String = "${noteName.label(system)}$octave"

    override fun compareTo(other: Pitch): Int = diatonicStep.compareTo(other.diatonicStep)

    companion object {
        private const val E4_DIATONIC_STEP = 4 * 7 + 2

        val C3 = Pitch(NoteName.DO, 3)
        val D3 = Pitch(NoteName.RE, 3)
        val E3 = Pitch(NoteName.MI, 3)
        val F3 = Pitch(NoteName.FA, 3)
        val G3 = Pitch(NoteName.SOL, 3)
        val A3 = Pitch(NoteName.LA, 3)
        val B3 = Pitch(NoteName.SI, 3)

        val C4 = Pitch(NoteName.DO, 4)
        val D4 = Pitch(NoteName.RE, 4)
        val E4 = Pitch(NoteName.MI, 4)
        val F4 = Pitch(NoteName.FA, 4)
        val G4 = Pitch(NoteName.SOL, 4)
        val A4 = Pitch(NoteName.LA, 4)
        val B4 = Pitch(NoteName.SI, 4)

        val C5 = Pitch(NoteName.DO, 5)
        val D5 = Pitch(NoteName.RE, 5)
        val E5 = Pitch(NoteName.MI, 5)
        val F5 = Pitch(NoteName.FA, 5)
        val G5 = Pitch(NoteName.SOL, 5)
        val A5 = Pitch(NoteName.LA, 5)

        val ALL_SUPPORTED: List<Pitch> = listOf(
            C3, D3, E3, F3, G3, A3, B3,
            C4, D4, E4, F4, G4, A4, B4,
            C5, D5, E5, F5, G5, A5
        )

        val TREBLE_STANDARD: List<Pitch> = listOf(
            C4, D4, E4, F4, G4, A4, B4, C5, D5, E5, F5, G5, A5
        )

        val OCTAVE_4: List<Pitch> = listOf(C4, D4, E4, F4, G4, A4, B4)
        val TWO_OCTAVES_LOW_MID: List<Pitch> = listOf(
            C3, D3, E3, F3, G3, A3, B3, C4, D4, E4, F4, G4, A4, B4
        )

        private val byIdMap: Map<String, Pitch> = ALL_SUPPORTED.associateBy { it.id }

        fun fromId(id: String): Pitch? = byIdMap[id]
    }
}

enum class Instrument(val assetFolder: String, val displayName: String, val shortName: String) {
    PIANO("piano", "Pianoforte", "Piano"),
    GUITAR("guitar", "Chitarra acustica", "Chitarra")
}

enum class PracticeMode(val displayName: String) {
    SIGHT_READING("Lettura"),
    EAR_TRAINING("Orecchio")
}

enum class ReferenceToneMode(val displayName: String, val description: String) {
    AUTO("Automatico", "Suona sempre il Do centrale prima della nota"),
    ON_DEMAND("A richiesta", "Premi 'Ascolta Do' quando vuoi un riferimento"),
    NONE("Nessuno", "Solo la nota misteriosa (sfida pura!)")
}

enum class ThemePreference(val displayName: String) {
    SYSTEM("Automatico"),
    LIGHT("Chiaro"),
    DARK("Scuro")
}

data class CatRank(
    val level: Int,
    val title: String,
    val minXp: Int,
    val nextLevelXp: Int?
) {
    companion object {
        private val ranks = listOf(
            CatRank(1, "Gattino Curioso", 0, 150),
            CatRank(2, "Micio Solfeggiante", 150, 400),
            CatRank(3, "Gatto Melodico", 400, 800),
            CatRank(4, "Virtuoso delle Fusa", 800, 1500),
            CatRank(5, "Maestro Miagolante", 1500, 2500),
            CatRank(6, "Leggenda del Pentagramma", 2500, null)
        )

        fun forXp(totalXp: Int): CatRank {
            return ranks.lastOrNull { totalXp >= it.minXp } ?: ranks.first()
        }
    }
}
