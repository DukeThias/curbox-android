package neth.iecal.curbox.data.db

import androidx.room.Entity

@Entity(tableName = "latin_vocab_progress", primaryKeys = ["wordId"])
data class LatinVocabProgressEntity(
    val wordId: Int,
    val box: Int = 0,
    val timesCorrect: Int = 0,
    val timesWrong: Int = 0,
    val lastSeen: Long = 0L
)
