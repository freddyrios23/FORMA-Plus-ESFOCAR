package cl.duoc.esfocar.data.trivia

import com.google.gson.annotations.SerializedName

data class TriviaResponse(
    @SerializedName("response_code")
    val responseCode: Int,
    val results: List<TriviaQuestion>
)

data class TriviaQuestion(
    val category: String,
    val difficulty: String,
    val question: String,

    @SerializedName("correct_answer")
    val correctAnswer: String,

    @SerializedName("incorrect_answers")
    val incorrectAnswers: List<String>
)


