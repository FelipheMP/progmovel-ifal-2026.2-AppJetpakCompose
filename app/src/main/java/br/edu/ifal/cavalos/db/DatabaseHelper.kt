package br.edu.ifal.cavalos.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.edu.ifal.cavalos.domain.Treino

@Database(entities = [Treino::class], version = 1, exportSchema = false)
abstract class DatabaseHelper : RoomDatabase() {
    abstract fun treinoDao(): TreinoDao

    companion object {
        fun getInstance(context: Context): DatabaseHelper =
            Room.databaseBuilder(context.applicationContext, DatabaseHelper::class.java, "cavalos.db")
                .build()
    }
}
