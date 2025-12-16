package ma.ensaf.fitnesstracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class StatsFragment : Fragment() {

    private lateinit var database: WorkoutDatabase
    private lateinit var caloriesChart: BarChart
    private lateinit var totalWorkoutsStats: TextView
    private lateinit var totalCaloriesStats: TextView
    private lateinit var averageCalories: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = WorkoutDatabase(requireContext())

        // Initialiser les vues
        caloriesChart = view.findViewById(R.id.caloriesChart)
        totalWorkoutsStats = view.findViewById(R.id.totalWorkoutsStats)
        totalCaloriesStats = view.findViewById(R.id.totalCaloriesStats)
        averageCalories = view.findViewById(R.id.averageCalories)

        // Charger les statistiques
        loadStats()
        setupChart()
    }

    private fun loadStats() {
        val totalWorkouts = database.getTotalWorkouts()
        val totalCalories = database.getTotalCaloriesBurned()
        val average = if (totalWorkouts > 0) totalCalories / totalWorkouts else 0

        totalWorkoutsStats.text = totalWorkouts.toString()
        totalCaloriesStats.text = "$totalCalories kcal"
        averageCalories.text = "$average kcal"
    }

    private fun setupChart() {
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        // Récupérer les données des 7 derniers jours
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())

        for (i in 6 downTo 0) {
            val date = calendar.time
            val dateString = dateFormat.format(date)
            labels.add(dateString)

            // Récupérer les calories pour cette date
            val calories = database.getCaloriesForDate(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date))
            entries.add(BarEntry(i.toFloat(), calories.toFloat()))

            calendar.add(Calendar.DAY_OF_MONTH, -1)
        }

        // Inverser pour avoir l'ordre chronologique
        entries.reverse()
        labels.reverse()

        // Configuration du dataset
        val dataSet = BarDataSet(entries, "Calories brûlées")
        dataSet.color = Color.parseColor("#1976D2")
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 10f

        val barData = BarData(dataSet)
        barData.barWidth = 0.9f

        // Configuration du graphique
        caloriesChart.data = barData
        caloriesChart.description.isEnabled = false
        caloriesChart.legend.isEnabled = true
        caloriesChart.setFitBars(true)
        caloriesChart.animateY(1000)

        // Configuration de l'axe X
        val xAxis = caloriesChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)

        // Configuration des axes Y
        caloriesChart.axisLeft.axisMinimum = 0f
        caloriesChart.axisRight.isEnabled = false

        caloriesChart.invalidate()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
        setupChart()
    }
}