package com.doremiao.app.domain.model

data class SkillUnit(
    val id: String,
    val mode: PracticeMode,
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val accentDarkHex: Long,
    val lessons: List<LessonDefinition>
)

data class LessonDefinition(
    val id: String,
    val unitId: String,
    val mode: PracticeMode,
    val orderInPath: Int,
    val title: String,
    val subtitle: String,
    val pitches: List<Pitch>,
    val questionCount: Int = 10,
    val referenceToneMode: ReferenceToneMode = ReferenceToneMode.NONE,
    val mixInstruments: Boolean = false,
    val isBossChallenge: Boolean = false
)

object Curriculum {

    val sightReadingUnits: List<SkillUnit> = listOf(
        SkillUnit(
            id = "sr_u1",
            mode = PracticeMode.SIGHT_READING,
            unitNumber = 1,
            title = "Le prime zampate",
            subtitle = "Do4 – Sol4 · Le basi del pentagramma",
            accentHex = 0xFF2EC4B6,
            accentDarkHex = 0xFF1E9B8F,
            lessons = listOf(
                LessonDefinition(
                    id = "sr_u1_l1",
                    unitId = "sr_u1",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 0,
                    title = "Do, Re, Mi",
                    subtitle = "Taglio addizionale e prima linea",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4)
                ),
                LessonDefinition(
                    id = "sr_u1_l2",
                    unitId = "sr_u1",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 1,
                    title = "Fa e Sol",
                    subtitle = "Primo spazio e linea del Sol",
                    pitches = listOf(Pitch.E4, Pitch.F4, Pitch.G4)
                ),
                LessonDefinition(
                    id = "sr_u1_l3",
                    unitId = "sr_u1",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 2,
                    title = "Cinque note felici",
                    subtitle = "Allena Do, Re, Mi, Fa e Sol insieme",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4)
                ),
                LessonDefinition(
                    id = "sr_u1_l4",
                    unitId = "sr_u1",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 3,
                    title = "Sfida Unità 1",
                    subtitle = "Completa le basi del pentagramma!",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4),
                    questionCount = 12,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "sr_u2",
            mode = PracticeMode.SIGHT_READING,
            unitNumber = 2,
            title = "Saliamo in alto",
            subtitle = "La4 – Do5 · Fino all'ottava completa",
            accentHex = 0xFFFF8A3D,
            accentDarkHex = 0xFFD96A1E,
            lessons = listOf(
                LessonDefinition(
                    id = "sr_u2_l1",
                    unitId = "sr_u2",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 4,
                    title = "La e Si",
                    subtitle = "Secondo spazio e linea centrale",
                    pitches = listOf(Pitch.G4, Pitch.A4, Pitch.B4)
                ),
                LessonDefinition(
                    id = "sr_u2_l2",
                    unitId = "sr_u2",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 5,
                    title = "Il Do acuto",
                    subtitle = "Terzo spazio: chiudiamo l'ottava",
                    pitches = listOf(Pitch.A4, Pitch.B4, Pitch.C5)
                ),
                LessonDefinition(
                    id = "sr_u2_l3",
                    unitId = "sr_u2",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 6,
                    title = "Ottava completa",
                    subtitle = "Tutte le note da Do4 a Do5",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4, Pitch.A4, Pitch.B4, Pitch.C5)
                ),
                LessonDefinition(
                    id = "sr_u2_l4",
                    unitId = "sr_u2",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 7,
                    title = "Sfida Unità 2",
                    subtitle = "Padroneggia la prima ottava!",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4, Pitch.A4, Pitch.B4, Pitch.C5),
                    questionCount = 12,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "sr_u3",
            mode = PracticeMode.SIGHT_READING,
            unitNumber = 3,
            title = "Sui tetti del pentagramma",
            subtitle = "Re5 – Fa5 · Le linee superiori",
            accentHex = 0xFF4C8BF5,
            accentDarkHex = 0xFF2D68CC,
            lessons = listOf(
                LessonDefinition(
                    id = "sr_u3_l1",
                    unitId = "sr_u3",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 8,
                    title = "Re e Mi alti",
                    subtitle = "Quarta linea e quarto spazio",
                    pitches = listOf(Pitch.C5, Pitch.D5, Pitch.E5)
                ),
                LessonDefinition(
                    id = "sr_u3_l2",
                    unitId = "sr_u3",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 9,
                    title = "In cima con il Fa",
                    subtitle = "Raggiungi la quinta linea",
                    pitches = listOf(Pitch.D5, Pitch.E5, Pitch.F5)
                ),
                LessonDefinition(
                    id = "sr_u3_l3",
                    unitId = "sr_u3",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 10,
                    title = "Tutto il pentagramma",
                    subtitle = "Da Do4 fino al Fa5",
                    pitches = listOf(
                        Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4,
                        Pitch.A4, Pitch.B4, Pitch.C5, Pitch.D5, Pitch.E5, Pitch.F5
                    )
                ),
                LessonDefinition(
                    id = "sr_u3_l4",
                    unitId = "sr_u3",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 11,
                    title = "Sfida Unità 3",
                    subtitle = "Lettura agile su tutte e 5 le linee!",
                    pitches = listOf(
                        Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4,
                        Pitch.A4, Pitch.B4, Pitch.C5, Pitch.D5, Pitch.E5, Pitch.F5
                    ),
                    questionCount = 12,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "sr_u4",
            mode = PracticeMode.SIGHT_READING,
            unitNumber = 4,
            title = "Salto oltre le linee",
            subtitle = "Sol5 – La5 · Tagli addizionali e maestria",
            accentHex = 0xFF9B6BFF,
            accentDarkHex = 0xFF7645DC,
            lessons = listOf(
                LessonDefinition(
                    id = "sr_u4_l1",
                    unitId = "sr_u4",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 12,
                    title = "Sol e La acuti",
                    subtitle = "Sopra il rigo e primo taglio addizionale",
                    pitches = listOf(Pitch.E5, Pitch.F5, Pitch.G5, Pitch.A5)
                ),
                LessonDefinition(
                    id = "sr_u4_l2",
                    unitId = "sr_u4",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 13,
                    title = "Salti da gatto",
                    subtitle = "Confronta i tagli addizionali bassi e alti",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.B4, Pitch.C5, Pitch.G5, Pitch.A5)
                ),
                LessonDefinition(
                    id = "sr_u4_l3",
                    unitId = "sr_u4",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 14,
                    title = "Estensione completa",
                    subtitle = "Tutte le 13 note in chiave di violino",
                    pitches = Pitch.TREBLE_STANDARD
                ),
                LessonDefinition(
                    id = "sr_u4_l4",
                    unitId = "sr_u4",
                    mode = PracticeMode.SIGHT_READING,
                    orderInPath = 15,
                    title = "Esame del Maestro",
                    subtitle = "La prova finale di lettura!",
                    pitches = Pitch.TREBLE_STANDARD,
                    questionCount = 12,
                    isBossChallenge = true
                )
            )
        )
    )

    val earTrainingUnits: List<SkillUnit> = listOf(
        SkillUnit(
            id = "ear_u1",
            mode = PracticeMode.EAR_TRAINING,
            unitNumber = 1,
            title = "Orecchie tese",
            subtitle = "Do4 – Sol4 · Con riferimento Do automatico",
            accentHex = 0xFFFF8A3D,
            accentDarkHex = 0xFFD96A1E,
            lessons = listOf(
                LessonDefinition(
                    id = "ear_u1_l1",
                    unitId = "ear_u1",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 0,
                    title = "Do, Re, Mi a orecchio",
                    subtitle = "Ascolta il Do di riferimento e riconosci la nota",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4),
                    referenceToneMode = ReferenceToneMode.AUTO
                ),
                LessonDefinition(
                    id = "ear_u1_l2",
                    unitId = "ear_u1",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 1,
                    title = "Fa e Sol",
                    subtitle = "Quarta e quinta dal Do centrale",
                    pitches = listOf(Pitch.C4, Pitch.E4, Pitch.F4, Pitch.G4),
                    referenceToneMode = ReferenceToneMode.AUTO
                ),
                LessonDefinition(
                    id = "ear_u1_l3",
                    unitId = "ear_u1",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 2,
                    title = "Le prime 5 note",
                    subtitle = "Distingui Do, Re, Mi, Fa e Sol",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4),
                    referenceToneMode = ReferenceToneMode.AUTO
                ),
                LessonDefinition(
                    id = "ear_u1_l4",
                    unitId = "ear_u1",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 3,
                    title = "Sfida Orecchio 1",
                    subtitle = "Conferma le prime cinque note!",
                    pitches = listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4),
                    questionCount = 12,
                    referenceToneMode = ReferenceToneMode.AUTO,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "ear_u2",
            mode = PracticeMode.EAR_TRAINING,
            unitNumber = 2,
            title = "Tutta l'ottava",
            subtitle = "Do4 – Si4 · Riferimento progressivo",
            accentHex = 0xFF2EC4B6,
            accentDarkHex = 0xFF1E9B8F,
            lessons = listOf(
                LessonDefinition(
                    id = "ear_u2_l1",
                    unitId = "ear_u2",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 4,
                    title = "La e Si",
                    subtitle = "Le note più acute dell'ottava centrale",
                    pitches = listOf(Pitch.G4, Pitch.A4, Pitch.B4, Pitch.C4),
                    referenceToneMode = ReferenceToneMode.AUTO
                ),
                LessonDefinition(
                    id = "ear_u2_l2",
                    unitId = "ear_u2",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 5,
                    title = "Le 7 note insieme",
                    subtitle = "Scala completa di Do maggiore",
                    pitches = Pitch.OCTAVE_4,
                    referenceToneMode = ReferenceToneMode.AUTO
                ),
                LessonDefinition(
                    id = "ear_u2_l3",
                    unitId = "ear_u2",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 6,
                    title = "Riferimento a richiesta",
                    subtitle = "Usa il tasto 'Ascolta Do' solo se ti serve",
                    pitches = Pitch.OCTAVE_4,
                    referenceToneMode = ReferenceToneMode.ON_DEMAND
                ),
                LessonDefinition(
                    id = "ear_u2_l4",
                    unitId = "ear_u2",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 7,
                    title = "Sfida Orecchio 2",
                    subtitle = "Padroneggia l'ottava centrale!",
                    pitches = Pitch.OCTAVE_4,
                    questionCount = 12,
                    referenceToneMode = ReferenceToneMode.ON_DEMAND,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "ear_u3",
            mode = PracticeMode.EAR_TRAINING,
            unitNumber = 3,
            title = "Due ottave e due strumenti",
            subtitle = "Do4 – La5 · Pianoforte e Chitarra acustica",
            accentHex = 0xFF4C8BF5,
            accentDarkHex = 0xFF2D68CC,
            lessons = listOf(
                LessonDefinition(
                    id = "ear_u3_l1",
                    unitId = "ear_u3",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 8,
                    title = "Ottava acuta",
                    subtitle = "Riconosci le note da Do5 a La5",
                    pitches = listOf(Pitch.C5, Pitch.D5, Pitch.E5, Pitch.F5, Pitch.G5, Pitch.A5),
                    referenceToneMode = ReferenceToneMode.ON_DEMAND
                ),
                LessonDefinition(
                    id = "ear_u3_l2",
                    unitId = "ear_u3",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 9,
                    title = "Salti d'ottava",
                    subtitle = "Riconosci il nome della nota su due ottave",
                    pitches = Pitch.TREBLE_STANDARD,
                    referenceToneMode = ReferenceToneMode.ON_DEMAND
                ),
                LessonDefinition(
                    id = "ear_u3_l3",
                    unitId = "ear_u3",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 10,
                    title = "Piano e Chitarra",
                    subtitle = "Strumenti alternati a sorpresa!",
                    pitches = Pitch.TREBLE_STANDARD,
                    referenceToneMode = ReferenceToneMode.ON_DEMAND,
                    mixInstruments = true
                ),
                LessonDefinition(
                    id = "ear_u3_l4",
                    unitId = "ear_u3",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 11,
                    title = "Sfida Orecchio 3",
                    subtitle = "Due ottave, due timbri!",
                    pitches = Pitch.TREBLE_STANDARD,
                    questionCount = 12,
                    referenceToneMode = ReferenceToneMode.ON_DEMAND,
                    mixInstruments = true,
                    isBossChallenge = true
                )
            )
        ),
        SkillUnit(
            id = "ear_u4",
            mode = PracticeMode.EAR_TRAINING,
            unitNumber = 4,
            title = "Orecchio felino",
            subtitle = "Note libere su due ottave · Senza guida",
            accentHex = 0xFF9B6BFF,
            accentDarkHex = 0xFF7645DC,
            lessons = listOf(
                LessonDefinition(
                    id = "ear_u4_l1",
                    unitId = "ear_u4",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 12,
                    title = "Note libere",
                    subtitle = "Ottava centrale senza riferimento",
                    pitches = Pitch.OCTAVE_4,
                    referenceToneMode = ReferenceToneMode.NONE
                ),
                LessonDefinition(
                    id = "ear_u4_l2",
                    unitId = "ear_u4",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 13,
                    title = "Registro grave e medio",
                    subtitle = "Da Do3 a Si4 senza riferimento",
                    pitches = Pitch.TWO_OCTAVES_LOW_MID,
                    referenceToneMode = ReferenceToneMode.NONE
                ),
                LessonDefinition(
                    id = "ear_u4_l3",
                    unitId = "ear_u4",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 14,
                    title = "Duetto felino",
                    subtitle = "Piano e Chitarra da Do3 a La5",
                    pitches = Pitch.ALL_SUPPORTED,
                    referenceToneMode = ReferenceToneMode.NONE,
                    mixInstruments = true
                ),
                LessonDefinition(
                    id = "ear_u4_l4",
                    unitId = "ear_u4",
                    mode = PracticeMode.EAR_TRAINING,
                    orderInPath = 15,
                    title = "Esame Orecchio d'Oro",
                    subtitle = "La sfida suprema di ascolto!",
                    pitches = Pitch.ALL_SUPPORTED,
                    questionCount = 12,
                    referenceToneMode = ReferenceToneMode.NONE,
                    mixInstruments = true,
                    isBossChallenge = true
                )
            )
        )
    )

    val allLessons: List<LessonDefinition> =
        (sightReadingUnits + earTrainingUnits).flatMap { it.lessons }

    private val lessonByIdMap: Map<String, LessonDefinition> = allLessons.associateBy { it.id }

    fun unitsFor(mode: PracticeMode): List<SkillUnit> = when (mode) {
        PracticeMode.SIGHT_READING -> sightReadingUnits
        PracticeMode.EAR_TRAINING -> earTrainingUnits
    }

    fun lessonById(id: String): LessonDefinition? = lessonByIdMap[id]

    fun isLessonUnlocked(
        lesson: LessonDefinition,
        completedLessonIds: Set<String>
    ): Boolean {
        if (lesson.orderInPath == 0) return true
        val prevLesson = unitsFor(lesson.mode)
            .flatMap { it.lessons }
            .firstOrNull { it.orderInPath == lesson.orderInPath - 1 }
        return prevLesson == null || prevLesson.id in completedLessonIds
    }
}
