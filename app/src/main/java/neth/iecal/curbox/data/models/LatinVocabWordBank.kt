package neth.iecal.curbox.data.models

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object LatinVocabWordBank {

    private const val ASSET_FILE_NAME = "vocabulary.json"

    @Volatile
    private var words: List<LatinVocabWord>? = null

    fun get(context: Context): List<LatinVocabWord> {
        words?.let { return it }
        synchronized(this) {
            words?.let { return it }
            val loaded = load(context)
            words = loaded
            return loaded
        }
    }

    private fun load(context: Context): List<LatinVocabWord> {
        val type = object : TypeToken<List<LatinVocabWord>>() {}.type
        context.applicationContext.assets.open(ASSET_FILE_NAME).bufferedReader().use { reader ->
            return Gson().fromJson(reader, type)
        }
    }
}
