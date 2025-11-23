    package com.example.paperbuddy.data.local

    import androidx.room.Entity
    import androidx.room.PrimaryKey

    @Entity(tableName = "papers")
    data class Paper(
        @PrimaryKey(autoGenerate = true)
        val id: Int = 0,
        val subject: String,
        val topic: String,
        val classGrade:String,
        val timeLimitMinutes: Int,
        val difficulty: String,
        val timestamp: Long = System.currentTimeMillis()
    )