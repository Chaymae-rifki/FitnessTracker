package ma.ensaf.fitnesstracker

data class WorkoutProgram(
    val id: Int,
    val name: String,
    val level: String, // "Débutant", "Intermédiaire", "Avancé"
    val description: String,
    val exercises: List<ProgramExercise>,
    val duration: Int // durée totale en minutes
)

data class ProgramExercise(
    val name: String,
    val sets: Int,
    val reps: Int,
    val restTime: Int // temps de repos en secondes
)

object PredefinedPrograms {
    fun getAllPrograms(): List<WorkoutProgram> {
        return listOf(
            WorkoutProgram(
                id = 1,
                name = "Programme Débutant - Full Body",
                level = "Débutant",
                description = "Programme complet pour débuter le fitness",
                duration = 30,
                exercises = listOf(
                    ProgramExercise("Pompes", 3, 10, 60),
                    ProgramExercise("Squats", 3, 15, 60),
                    ProgramExercise("Planche", 3, 30, 45),
                    ProgramExercise("Fentes", 3, 10, 60)
                )
            ),
            WorkoutProgram(
                id = 2,
                name = "Programme Intermédiaire - Force",
                level = "Intermédiaire",
                description = "Développement de la force musculaire",
                duration = 45,
                exercises = listOf(
                    ProgramExercise("Pompes diamant", 4, 12, 45),
                    ProgramExercise("Squats bulgares", 4, 12, 60),
                    ProgramExercise("Tractions", 4, 8, 90),
                    ProgramExercise("Dips", 4, 10, 60),
                    ProgramExercise("Burpees", 3, 15, 60)
                )
            ),
            WorkoutProgram(
                id = 3,
                name = "Programme Avancé - HIIT",
                level = "Avancé",
                description = "Entraînement haute intensité",
                duration = 30,
                exercises = listOf(
                    ProgramExercise("Burpees", 5, 20, 30),
                    ProgramExercise("Mountain climbers", 5, 30, 30),
                    ProgramExercise("Jump squats", 5, 20, 30),
                    ProgramExercise("Pompes explosives", 5, 15, 30),
                    ProgramExercise("Sprint sur place", 5, 30, 30)
                )
            ),
            WorkoutProgram(
                id = 4,
                name = "Programme Cardio",
                level = "Intermédiaire",
                description = "Amélioration de l'endurance cardiovasculaire",
                duration = 40,
                exercises = listOf(
                    ProgramExercise("Jumping jacks", 4, 30, 30),
                    ProgramExercise("Course sur place", 4, 60, 45),
                    ProgramExercise("Montées de genoux", 4, 40, 30),
                    ProgramExercise("Corde à sauter", 4, 60, 60)
                )
            ),
            WorkoutProgram(
                id = 5,
                name = "Programme Flexibilité",
                level = "Débutant",
                description = "Étirements et mobilité",
                duration = 20,
                exercises = listOf(
                    ProgramExercise("Étirement quadriceps", 3, 30, 15),
                    ProgramExercise("Étirement ischio-jambiers", 3, 30, 15),
                    ProgramExercise("Chat-vache (yoga)", 3, 15, 15),
                    ProgramExercise("Torsion assise", 3, 20, 15)
                )
            )
        )
    }
}