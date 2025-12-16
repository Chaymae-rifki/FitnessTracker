package ma.ensaf.fitnesstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProgramAdapter(
    private val programs: List<WorkoutProgram>,
    private val onStartClick: (WorkoutProgram) -> Unit
) : RecyclerView.Adapter<ProgramAdapter.ProgramViewHolder>() {

    class ProgramViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val programName: TextView = itemView.findViewById(R.id.programName)
        val programLevel: TextView = itemView.findViewById(R.id.programLevel)
        val programDescription: TextView = itemView.findViewById(R.id.programDescription)
        val programDuration: TextView = itemView.findViewById(R.id.programDuration)
        val btnStartProgram: Button = itemView.findViewById(R.id.btnStartProgram)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgramViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_program, parent, false)
        return ProgramViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgramViewHolder, position: Int) {
        val program = programs[position]

        holder.programName.text = program.name
        holder.programLevel.text = program.level
        holder.programDescription.text = program.description
        holder.programDuration.text = "⏱️ ${program.duration} min"

        holder.btnStartProgram.setOnClickListener {
            onStartClick(program)
        }
    }

    override fun getItemCount() = programs.size
}