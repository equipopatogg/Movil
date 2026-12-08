package com.pactogg.app.feature.onboarding

/**
 * Un paso del tutorial: qué botón es, dónde está y para qué sirve. [target] es el botón real que se resalta;
 * null para los pasos sin botón (bienvenida). Si el botón no está en pantalla se muestra [where] en texto.
 */
data class TutorialStep(val title: String, val where: String, val body: String, val target: TourTarget?)

/** PL-15: recorrido encima de la app. El orden va de arriba hacia abajo en Inicio y termina en la barra de abajo. */
object TutorialSteps {
    const val MaxBody = 240

    val all = listOf(
        TutorialStep("Bienvenido a PactoGG", "Toda la app",
            "Te mostramos para qué sirve cada botón. Aquí retas a tus amigos, demuestras lo que hiciste " +
                "y el grupo decide. Solo se usan puntos virtuales: nunca dinero real.", null),
        TutorialStep("Tu grupo", "Inicio · arriba",
            "Aquí ves en qué grupo estás. Tócalo para cambiar de grupo, crear uno o unirte con un código.",
            TourTarget.GROUP),
        TutorialStep("Nuevo pacto", "Inicio · Nuevo pacto (o Crear, en la barra de abajo)",
            "Crea un reto: juego, qué hay que conseguir y fecha límite. Eliges rival o todo el grupo, " +
                "la recompensa y la fianza en puntos.", TourTarget.NEW_PACT),
        TutorialStep("Por voz", "Inicio · Por voz",
            "Dicta el reto, por ejemplo \"le gano 3 partidas de Halo a Toño\". La IA arma el borrador " +
                "y tú lo revisas antes de crearlo.", TourTarget.VOICE),
        TutorialStep("Ranking", "Inicio · Ranking",
            "Quién cumple su palabra en tu grupo, la Fama y Los Tramposos.", TourTarget.RANKING),
        TutorialStep("Tablero de retos", "Inicio · Tablero de retos",
            "Los pactos de tu grupo. Ahí tu rival acepta el reto y quien lo cumple sube la evidencia: " +
                "una captura o un enlace.", TourTarget.BOARD),
        TutorialStep("Jurado", "Inicio · Jurado",
            "Cuando te toca, votas si el reto se cumplió o fue trampa según la evidencia. " +
                "Se necesitan al menos 3 personas en el grupo.", TourTarget.JURY),
        TutorialStep("Avisos", "Campana, arriba",
            "Te avisa de retos nuevos, votos y resultados. El número dice cuántos no has leído.",
            TourTarget.BELL),
        TutorialStep("Tu perfil", "Tu avatar, arriba a la derecha",
            "Apodo, avatar, privacidad, cerrar sesión o eliminar cuenta. Este tutorial está en " +
                "Perfil · Cómo usar PactoGG.", TourTarget.PROFILE),
        TutorialStep("Explorar e Ideas con IA", "Barra de abajo · Explorar",
            "Ideas del día y \"Ideas con IA\": escribes un juego y la IA te propone 3 retos.",
            TourTarget.EXPLORE),
        TutorialStep("Torneos", "Barra de abajo · Torneos",
            "Torneos entre grupos con bracket. Al reportar con foto, la app lee el marcador.",
            TourTarget.TOURNAMENTS),
        TutorialStep("Grupos", "Barra de abajo · Grupos",
            "Tus grupos, sus miembros y el código para invitar. ¡Listo, ya puedes jugar!",
            TourTarget.GROUPS),
    )
}

/** Posición dentro del tutorial, sin Android, para probar la navegación. */
data class TutorialPager(val index: Int = 0, val total: Int = TutorialSteps.all.size) {
    val isFirst get() = index == 0
    val isLast get() = index == total - 1
    fun next() = copy(index = (index + 1).coerceAtMost(total - 1))
    fun back() = copy(index = (index - 1).coerceAtLeast(0))
}
