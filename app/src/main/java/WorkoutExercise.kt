package ma.ensaf.fitnesstracker

data class WorkoutExercise(
    val id: Long = 0,
    val name: String,
    val sets: Int,
    val reps: Int,
    val category: String, // "Force", "Cardio", "Flexibilité"
    val date: String,
    val duration: Int = 0, // en minutes
    val calories: Int = 0
)