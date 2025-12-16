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
import com.google.android.material.textfield.TextInputEditText

class ProfileFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var database: WorkoutDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("FitnessPrefs", Context.MODE_PRIVATE)
        database = WorkoutDatabase(requireContext())

        // Calculateur IMC
        setupIMCCalculator(view)

        // Objectifs
        setupGoals(view)

        // Bouton effacer données
        view.findViewById<Button>(R.id.btnClearData).setOnClickListener {
            showClearDataDialog()
        }
    }

    private fun setupIMCCalculator(view: View) {
        val editWeight = view.findViewById<TextInputEditText>(R.id.editWeight)
        val editHeight = view.findViewById<TextInputEditText>(R.id.editHeight)
        val btnCalculateIMC = view.findViewById<Button>(R.id.btnCalculateIMC)
        val imcResultText = view.findViewById<TextView>(R.id.imcResultText)

        // Charger les valeurs sauvegardées
        val savedWeight = sharedPreferences.getFloat("weight", 0f)
        val savedHeight = sharedPreferences.getFloat("height", 0f)

        if (savedWeight > 0) editWeight.setText(savedWeight.toString())
        if (savedHeight > 0) editHeight.setText(savedHeight.toString())

        btnCalculateIMC.setOnClickListener {
            val weight = editWeight.text.toString().toFloatOrNull()
            val height = editHeight.text.toString().toFloatOrNull()

            if (weight != null && height != null && height > 0) {
                // Sauvegarder les valeurs
                sharedPreferences.edit()
                    .putFloat("weight", weight)
                    .putFloat("height", height)
                    .apply()

                val heightInMeters = height / 100
                val imc = weight / (heightInMeters * heightInMeters)

                val category = when {
                    imc < 18.5 -> "Insuffisance pondérale"
                    imc < 25 -> "Poids normal ✅"
                    imc < 30 -> "Surpoids"
                    else -> "Obésité"
                }

                imcResultText.text = "IMC : %.1f - %s".format(imc, category)
                imcResultText.visibility = View.VISIBLE

                Toast.makeText(requireContext(), "IMC calculé et sauvegardé", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Veuillez entrer des valeurs valides", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupGoals(view: View) {
        val editCalorieGoal = view.findViewById<TextInputEditText>(R.id.editCalorieGoal)
        val editWorkoutGoal = view.findViewById<TextInputEditText>(R.id.editWorkoutGoal)
        val btnSaveGoals = view.findViewById<Button>(R.id.btnSaveGoals)

        // Charger les objectifs sauvegardés
        val savedCalorieGoal = sharedPreferences.getInt("calorieGoal", 0)
        val savedWorkoutGoal = sharedPreferences.getInt("workoutGoal", 0)

        if (savedCalorieGoal > 0) editCalorieGoal.setText(savedCalorieGoal.toString())
        if (savedWorkoutGoal > 0) editWorkoutGoal.setText(savedWorkoutGoal.toString())

        btnSaveGoals.setOnClickListener {
            val calorieGoal = editCalorieGoal.text.toString().toIntOrNull() ?: 0
            val workoutGoal = editWorkoutGoal.text.toString().toIntOrNull() ?: 0

            if (calorieGoal > 0 && workoutGoal > 0) {
                sharedPreferences.edit()
                    .putInt("calorieGoal", calorieGoal)
                    .putInt("workoutGoal", workoutGoal)
                    .apply()

                Toast.makeText(requireContext(), "Objectifs enregistrés ! 🎯", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Veuillez entrer des valeurs valides", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showClearDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Attention")
            .setMessage("Êtes-vous sûr de vouloir effacer toutes les données ? Cette action est irréversible.")
            .setPositiveButton("Oui, effacer") { _, _ ->
                database.clearAllData()
                sharedPreferences.edit().clear().apply()
                Toast.makeText(requireContext(), "Toutes les données ont été effacées", Toast.LENGTH_LONG).show()

                // Rafraîchir les champs
                view?.findViewById<TextInputEditText>(R.id.editWeight)?.setText("")
                view?.findViewById<TextInputEditText>(R.id.editHeight)?.setText("")
                view?.findViewById<TextInputEditText>(R.id.editCalorieGoal)?.setText("")
                view?.findViewById<TextInputEditText>(R.id.editWorkoutGoal)?.setText("")
                view?.findViewById<TextView>(R.id.imcResultText)?.visibility = View.GONE
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}