package ma.ensaf.fitnesstracker

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText

class HomeFragment : Fragment() {

    private lateinit var database: WorkoutDatabase
    private lateinit var programsRecyclerView: RecyclerView
    private lateinit var programAdapter: ProgramAdapter
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = WorkoutDatabase(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("FitnessPrefs", Context.MODE_PRIVATE)

        // Initialiser les statistiques
        updateStats(view)

        // Bouton commencer entraînement
        view.findViewById<Button>(R.id.btnStartWorkout).setOnClickListener {
            // Navigation vers l'onglet exercices
            (activity as? MainActivity)?.navigateToExercises()
        }

        // Bouton calculer IMC
        view.findViewById<Button>(R.id.btnCalculateIMC).setOnClickListener {
            showIMCDialog()
        }

        // Programmes d'entraînement
        programsRecyclerView = view.findViewById(R.id.programsRecyclerView)
        programsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        val programs = PredefinedPrograms.getAllPrograms()
        programAdapter = ProgramAdapter(programs) { program ->
            showProgramDetails(program)
        }
        programsRecyclerView.adapter = programAdapter
    }

    private fun updateStats(view: View) {
        val totalWorkouts = database.getTotalWorkouts()
        val totalCalories = database.getTotalCaloriesBurned()
        val streak = sharedPreferences.getInt("streak", 0)

        view.findViewById<TextView>(R.id.totalWorkoutsText).text = totalWorkouts.toString()
        view.findViewById<TextView>(R.id.totalCaloriesText).text = totalCalories.toString()
        view.findViewById<TextView>(R.id.streakText).text = streak.toString()
    }

    private fun showIMCDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_exercise, null)

        val editWeight = TextInputEditText(requireContext()).apply {
            hint = "Poids (kg)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        val editHeight = TextInputEditText(requireContext()).apply {
            hint = "Taille (cm)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 40, 50, 40)
            addView(editWeight)
            addView(editHeight)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Calculer votre IMC")
            .setView(layout)
            .setPositiveButton("Calculer") { _, _ ->
                val weight = editWeight.text.toString().toDoubleOrNull()
                val height = editHeight.text.toString().toDoubleOrNull()

                if (weight != null && height != null && height > 0) {
                    val heightInMeters = height / 100
                    val imc = weight / (heightInMeters * heightInMeters)
                    val category = when {
                        imc < 18.5 -> "Insuffisance pondérale"
                        imc < 25 -> "Poids normal"
                        imc < 30 -> "Surpoids"
                        else -> "Obésité"
                    }

                    AlertDialog.Builder(requireContext())
                        .setTitle("Résultat IMC")
                        .setMessage("Votre IMC : %.1f\nCatégorie : %s".format(imc, category))
                        .setPositiveButton("OK", null)
                        .show()
                } else {
                    Toast.makeText(requireContext(), "Valeurs invalides", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showProgramDetails(program: WorkoutProgram) {
        val exercisesList = program.exercises.joinToString("\n") {
            "• ${it.name}: ${it.sets}x${it.reps} (repos: ${it.restTime}s)"
        }

        AlertDialog.Builder(requireContext())
            .setTitle(program.name)
            .setMessage("Niveau : ${program.level}\n\nExercices :\n$exercisesList\n\nDurée totale : ${program.duration} minutes")
            .setPositiveButton("Démarrer") { _, _ ->
                startProgram(program)
            }
            .setNegativeButton("Fermer", null)
            .show()
    }

    private fun startProgram(program: WorkoutProgram) {
        // Ajouter tous les exercices du programme
        val currentDate = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date())

        program.exercises.forEach { exercise ->
            val workoutExercise = WorkoutExercise(
                name = exercise.name,
                sets = exercise.sets,
                reps = exercise.reps,
                category = "Force",
                date = currentDate,
                duration = program.duration / program.exercises.size,
                calories = 50 // Estimation
            )
            database.insertExercise(workoutExercise)
        }

        Toast.makeText(requireContext(), "Programme démarré ! ${program.exercises.size} exercices ajoutés", Toast.LENGTH_LONG).show()
        updateStats(requireView())
    }

    override fun onResume() {
        super.onResume()
        updateStats(requireView())
    }
}