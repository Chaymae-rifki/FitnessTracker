package ma.ensaf.fitnesstracker

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class ExercisesFragment : Fragment() {

    private lateinit var database: WorkoutDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WorkoutExerciseAdapter
    private lateinit var emptyView: TextView
    private val exercises = mutableListOf<WorkoutExercise>()
    private var currentFilter = "Tout"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exercises, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = WorkoutDatabase(requireContext())
        emptyView = view.findViewById(R.id.emptyView)

        // RecyclerView
        recyclerView = view.findViewById(R.id.exercisesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = WorkoutExerciseAdapter(exercises) { exercise ->
            deleteExercise(exercise)
        }
        recyclerView.adapter = adapter

        // Charger les exercices
        loadExercises()

        // Bouton ajouter
        view.findViewById<Button>(R.id.btnAddExercise).setOnClickListener {
            showAddExerciseDialog()
        }

        // Filtres de catégorie
        val chipGroup = view.findViewById<ChipGroup>(R.id.categoryChipGroup)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = view.findViewById<Chip>(checkedIds[0])
                currentFilter = when(chip.id) {
                    R.id.chipAll -> "Tout"
                    R.id.chipForce -> "Force"
                    R.id.chipCardio -> "Cardio"
                    R.id.chipFlexibility -> "Flexibilité"
                    else -> "Tout"
                }
                filterExercises()
            }
        }
    }

    private fun loadExercises() {
        val allExercises = database.getAllExercises()
        exercises.clear()
        exercises.addAll(allExercises)
        adapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun filterExercises() {
        val filtered = if (currentFilter == "Tout") {
            database.getAllExercises()
        } else {
            database.getExercisesByCategory(currentFilter)
        }
        exercises.clear()
        exercises.addAll(filtered)
        adapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (exercises.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showAddExerciseDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_exercise, null)

        val editName = dialogView.findViewById<TextInputEditText>(R.id.editExerciseName)
        val editSets = dialogView.findViewById<TextInputEditText>(R.id.editSets)
        val editReps = dialogView.findViewById<TextInputEditText>(R.id.editReps)
        val editDuration = dialogView.findViewById<TextInputEditText>(R.id.editDuration)
        val editCalories = dialogView.findViewById<TextInputEditText>(R.id.editCalories)
        val radioForce = dialogView.findViewById<RadioButton>(R.id.radioForce)
        val radioCardio = dialogView.findViewById<RadioButton>(R.id.radioCardio)
        val radioFlexibility = dialogView.findViewById<RadioButton>(R.id.radioFlexibility)

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Ajouter") { _, _ ->
                val name = editName.text.toString()
                val sets = editSets.text.toString().toIntOrNull() ?: 0
                val reps = editReps.text.toString().toIntOrNull() ?: 0
                val duration = editDuration.text.toString().toIntOrNull() ?: 0
                val calories = editCalories.text.toString().toIntOrNull() ?: 0

                val category = when {
                    radioForce.isChecked -> "Force"
                    radioCardio.isChecked -> "Cardio"
                    radioFlexibility.isChecked -> "Flexibilité"
                    else -> "Force"
                }

                if (name.isNotBlank() && sets > 0 && reps > 0) {
                    val currentDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(Date())

                    val exercise = WorkoutExercise(
                        name = name,
                        sets = sets,
                        reps = reps,
                        category = category,
                        date = currentDate,
                        duration = duration,
                        calories = calories
                    )

                    database.insertExercise(exercise)
                    loadExercises()
                    Toast.makeText(requireContext(), "Exercice ajouté!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Remplissez tous les champs obligatoires", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun deleteExercise(exercise: WorkoutExercise) {
        AlertDialog.Builder(requireContext())
            .setTitle("Supprimer l'exercice")
            .setMessage("Êtes-vous sûr de vouloir supprimer ${exercise.name} ?")
            .setPositiveButton("Oui") { _, _ ->
                val exerciseId = exercise.id.toLong()

                // CORRECTION: Remove .toInt() to pass the Long ID directly
                database.deleteExercise(exerciseId)

                // CORRECTION: Refresh the list so the item disappears from the screen
                loadExercises()

                Toast.makeText(requireContext(), "Exercice supprimé", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Non", null)
            .show()
    }


    override fun onResume() {
        super.onResume()
        loadExercises()
    }
}