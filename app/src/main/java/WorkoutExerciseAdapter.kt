package ma.ensaf.fitnesstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkoutExerciseAdapter(
    private val exercises: MutableList<WorkoutExercise>,
    private val onDeleteClick: (WorkoutExercise) -> Unit
) : RecyclerView.Adapter<WorkoutExerciseAdapter.ExerciseViewHolder>() {

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exerciseName: TextView = itemView.findViewById(R.id.exerciseName)
        val exerciseDetails: TextView = itemView.findViewById(R.id.exerciseDetails)
        val exerciseCategory: TextView = itemView.findViewById(R.id.exerciseCategory)
        val exerciseCalories: TextView = itemView.findViewById(R.id.exerciseCalories)
        val exerciseDate: TextView = itemView.findViewById(R.id.exerciseDate)
        val categoryIcon: TextView = itemView.findViewById(R.id.categoryIcon)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = exercises[position]

        holder.exerciseName.text = exercise.name
        holder.exerciseDetails.text = "${exercise.sets} séries x ${exercise.reps} reps"
        holder.exerciseCategory.text = exercise.category
        holder.exerciseCalories.text = "🔥 ${exercise.calories} kcal"
        holder.exerciseDate.text = exercise.date

        // Icône selon la catégorie
        holder.categoryIcon.text = when(exercise.category) {
            "Force" -> "💪"
            "Cardio" -> "🏃"
            "Flexibilité" -> "🧘"
            else -> "⭐"
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(exercise)
        }
    }

    override fun getItemCount() = exercises.size

    fun removeExercise(exercise: WorkoutExercise) {
        val position = exercises.indexOf(exercise)
        if (position != -1) {
            exercises.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun addExercise(exercise: WorkoutExercise) {
        exercises.add(0, exercise)
        notifyItemInserted(0)
    }

    fun updateExercises(newExercises: List<WorkoutExercise>) {
        exercises.clear()
        exercises.addAll(newExercises)
        notifyDataSetChanged()
    }
}