package neth.iecal.curbox.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface LatinVocabProgressDao {

    @Query("SELECT * FROM latin_vocab_progress")
    suspend fun getAll(): List<LatinVocabProgressEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(entity: LatinVocabProgressEntity)

    @Query(
        "UPDATE latin_vocab_progress SET box = :box, " +
            "timesCorrect = timesCorrect + :correctDelta, " +
            "timesWrong = timesWrong + :wrongDelta, " +
            "lastSeen = :seenAt WHERE wordId = :wordId"
    )
    suspend fun updateProgressInternal(
        wordId: Int,
        box: Int,
        correctDelta: Int,
        wrongDelta: Int,
        seenAt: Long
    )

    @Transaction
    suspend fun recordAnswer(wordId: Int, newBox: Int, wasCorrect: Boolean, seenAt: Long) {
        insertIfAbsent(LatinVocabProgressEntity(wordId, lastSeen = seenAt))
        updateProgressInternal(
            wordId = wordId,
            box = newBox,
            correctDelta = if (wasCorrect) 1 else 0,
            wrongDelta = if (wasCorrect) 0 else 1,
            seenAt = seenAt
        )
    }
}
