package ma.ensaf.fitnesstracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WorkoutDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "FitnessTracker.db"
        private const val DATABASE_VERSION = 1

        // Table des exercices
        const val TABLE_EXERCISES = "exercises"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_SETS = "sets"
        const val COLUMN_REPS = "reps"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_DATE = "date"
        const val COLUMN_DURATION = "duration"
        const val COLUMN_CALORIES = "calories"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_EXERCISES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_SETS INTEGER NOT NULL,
                $COLUMN_REPS INTEGER NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_DURATION INTEGER DEFAULT 0,
                $COLUMN_CALORIES INTEGER DEFAULT 0
            )
        """.trimIndent()

        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXERCISES")
        onCreate(db)
    }

    // Insérer un exercice
    fun insertExercise(exercise: WorkoutExercise): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, exercise.name)
            put(COLUMN_SETS, exercise.sets)
            put(COLUMN_REPS, exercise.reps)
            put(COLUMN_CATEGORY, exercise.category)
            put(COLUMN_DATE, exercise.date)
            put(COLUMN_DURATION, exercise.duration)
            put(COLUMN_CALORIES, exercise.calories)
        }

        return db.insert(TABLE_EXERCISES, null, values)
    }

    // Récupérer tous les exercices
    fun getAllExercises(): List<WorkoutExercise> {
        val exercises = mutableListOf<WorkoutExercise>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_EXERCISES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_DATE DESC"
        )

        while (cursor.moveToNext()) {
            // CORRECTION: Utiliser getLong pour l'ID
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            val sets = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SETS))
            val reps = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPS))
            val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
            val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
            val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))
            val calories = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES))

            exercises.add(
                WorkoutExercise(
                    id = id,
                    name = name,
                    sets = sets,
                    reps = reps,
                    category = category,
                    date = date,
                    duration = duration,
                    calories = calories
                )
            )
        }

        cursor.close()
        return exercises
    }

    // Récupérer les exercices par catégorie
    fun getExercisesByCategory(category: String): List<WorkoutExercise> {
        val exercises = mutableListOf<WorkoutExercise>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_EXERCISES,
            null,
            "$COLUMN_CATEGORY = ?",
            arrayOf(category),
            null,
            null,
            "$COLUMN_DATE DESC"
        )

        while (cursor.moveToNext()) {
            // CORRECTION: Utiliser getLong pour l'ID
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            val sets = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SETS))
            val reps = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPS))
            val cat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
            val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
            val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))
            val calories = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES))

            exercises.add(
                WorkoutExercise(
                    id = id,
                    name = name,
                    sets = sets,
                    reps = reps,
                    category = cat,
                    date = date,
                    duration = duration,
                    calories = calories
                )
            )
        }

        cursor.close()
        return exercises
    }

    // Supprimer un exercice
    fun deleteExercise(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_EXERCISES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Récupérer les calories pour une date spécifique
    fun getCaloriesForDate(date: String): Int {
        val db = readableDatabase
        var totalCalories = 0

        val cursor = db.query(
            TABLE_EXERCISES,
            arrayOf(COLUMN_CALORIES),
            "$COLUMN_DATE LIKE ?",
            arrayOf("$date%"),
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            totalCalories += cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES))
        }

        cursor.close()
        return totalCalories
    }

    // Récupérer le nombre total d'entraînements
    fun getTotalWorkouts(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_EXERCISES", null)
        var count = 0

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }

        cursor.close()
        return count
    }

    // Récupérer le total des calories brûlées
    fun getTotalCaloriesBurned(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM($COLUMN_CALORIES) FROM $TABLE_EXERCISES", null)
        var total = 0

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }

        cursor.close()
        return total
    }

    // Récupérer la moyenne des calories par séance
    fun getAverageCalories(): Int {
        val totalWorkouts = getTotalWorkouts()
        return if (totalWorkouts > 0) {
            getTotalCaloriesBurned() / totalWorkouts
        } else {
            0
        }
    }

    // Récupérer l'exercice le plus fréquent
    fun getMostFrequentExercise(): String {
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT $COLUMN_NAME, COUNT(*) as count 
            FROM $TABLE_EXERCISES 
            GROUP BY $COLUMN_NAME 
            ORDER BY count DESC 
            LIMIT 1
            """.trimIndent(),
            null
        )

        var exerciseName = "-"
        if (cursor.moveToFirst()) {
            exerciseName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
        }

        cursor.close()
        return exerciseName
    }

    // Récupérer les exercices des 7 derniers jours
    fun getRecentExercises(days: Int = 7): List<WorkoutExercise> {
        val exercises = mutableListOf<WorkoutExercise>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_EXERCISES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_DATE DESC",
            days.toString()
        )

        while (cursor.moveToNext()) {
            // CORRECTION: Utiliser getLong pour l'ID
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            val sets = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SETS))
            val reps = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPS))
            val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
            val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
            val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))
            val calories = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES))

            exercises.add(
                WorkoutExercise(
                    id = id,
                    name = name,
                    sets = sets,
                    reps = reps,
                    category = category,
                    date = date,
                    duration = duration,
                    calories = calories
                )
            )
        }

        cursor.close()
        return exercises
    }

    // Effacer toutes les données
    fun clearAllData() {
        val db = writableDatabase
        db.delete(TABLE_EXERCISES, null, null)
    }

    // Mettre à jour un exercice
    fun updateExercise(exercise: WorkoutExercise): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, exercise.name)
            put(COLUMN_SETS, exercise.sets)
            put(COLUMN_REPS, exercise.reps)
            put(COLUMN_CATEGORY, exercise.category)
            put(COLUMN_DATE, exercise.date)
            put(COLUMN_DURATION, exercise.duration)
            put(COLUMN_CALORIES, exercise.calories)
        }

        return db.update(TABLE_EXERCISES, values, "$COLUMN_ID = ?", arrayOf(exercise.id.toString()))
    }

    // Vérifier si la base de données est vide
    fun isEmpty(): Boolean {
        return getTotalWorkouts() == 0
    }
}
