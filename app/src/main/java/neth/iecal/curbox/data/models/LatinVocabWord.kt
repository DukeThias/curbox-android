package neth.iecal.curbox.data.models

import com.google.gson.annotations.SerializedName

data class LatinVocabWord(
    val id: Int,
    val latein: String,
    val lemma: String,
    val bedeutung: String = "",
    @SerializedName("antworten_ascii") val antwortenAscii: List<String>,
    @SerializedName("lektion_num") val lektionNum: Int,
    val wortart: String,
    val deklination: String? = null,
    val konjugation: String? = null
)
