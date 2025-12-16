package ma.ensaf.fitnesstracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Make sure the ID in activity_main.xml matches exactly "bottomNavigationView"
        bottomNavigationView = findViewById(R.id.bottomNavigationView)

        // Charger le fragment Home par défaut
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        // Gestion de la navigation
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.navigation_exercises -> {
                    loadFragment(ExercisesFragment())
                    true
                }
                R.id.navigation_stats -> {
                    loadFragment(StatsFragment())
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun navigateToExercises() {
        bottomNavigationView.selectedItemId = R.id.navigation_exercises
    }
}
