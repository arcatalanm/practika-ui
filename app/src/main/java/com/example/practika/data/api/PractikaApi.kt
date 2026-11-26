package com.example.practika.data.api
import com.example.practika.data.model.*

import com.google.gson.JsonObject
import retrofit2.http.*

interface PractikaApi {
    @GET("api/v1/content/tiempo") suspend fun weather(): WeatherInfo
    @POST suspend fun createEvaluation(@Url path: String, @Body body: JsonObject): AuthoringEvaluation
    @POST suspend fun createUnit(@Url path: String, @Body body: JsonObject): UnitInfo
    @POST suspend fun createQuestion(@Url path: String, @Body body: JsonObject): JsonObject
    @POST suspend fun createMaterial(@Url path: String, @Body body: JsonObject): Material
    @PUT suspend fun updateMaterial(@Url path: String, @Body body: JsonObject): Material
    @GET("api/v1/content/autoria/evaluaciones/{id}") suspend fun authoringEvaluation(@Path("id") id: Int): AuthoringDetail
    @Multipart @POST("api/v1/content/preguntas/{id}/archivos") suspend fun uploadQuestionFile(@Path("id") question: Int,@Query("tipo") type: String,@Part file: okhttp3.MultipartBody.Part): Material
    @GET("api/v1/academic/asignaturas") suspend fun subjects(): List<Subject>
    @GET("api/v1/content/unidades") suspend fun subjectUnits(@Query("idAsignatura") subject: Int): List<UnitDetail>
    @POST("api/v1/academic/objetivos") suspend fun createObjective(@Body body: JsonObject): JsonObject
    @Multipart @PUT("api/v1/auth/me/foto") suspend fun profilePhoto(@Part photo: okhttp3.MultipartBody.Part): User
    @GET("api/v1/grading/entregas") suspend fun submissions(@Query("idCursoPortal") course: Int? = null): List<Submission>
    @GET("api/v1/grading/entregas/mias") suspend fun mySubmissions(): List<Submission>
    @GET("api/v1/content/evaluaciones/{id}") suspend fun publishedEvaluation(@Path("id") id: Int): PublishedEvaluation
    @POST("api/v1/auth/login") suspend fun login(@Body body: LoginRequest): LoginResponse
    @GET("api/v1/auth/me") suspend fun me(): User
    @GET("api/v1/academic/secciones/asignaturas") suspend fun courses(): List<Course>
    @GET("api/v1/academic/secciones/asignaturas/{id}") suspend fun course(@Path("id") id: Int): Course
    @GET("api/v1/academic/secciones/asignaturas/{id}/lista") suspend fun courseRoster(@Path("id") id: Int): List<User>
    @GET("api/v1/academic/secciones/asignaturas/{id}/participantes") suspend fun participants(@Path("id") id: Int): List<User>
    @GET("api/v1/content/secciones/asignaturas/{id}/unidades") suspend fun units(@Path("id") id: Int): List<UnitDetail>
    @GET("api/v1/content/unidades/{id}") suspend fun unit(@Path("id") id: Int,@Query("idCursoPortal") course: Int? = null): UnitDetail
    @GET("api/v1/grading/entregas/estado") suspend fun submissionState(@Query("runEstudiante") run: Int,
        @Query("idEvaluacionAsignada") evaluation: Int): SubmissionState
    @POST("api/v1/grading/entregas") suspend fun submit(@Body body: SubmissionRequest): Submission
    @GET suspend fun list(@Url path: String, @QueryMap query: Map<String,String> = emptyMap()): List<JsonObject>
    @POST suspend fun create(@Url path: String, @Body body: JsonObject)
    @PUT suspend fun update(@Url path: String, @Body body: JsonObject)
    @PATCH suspend fun patch(@Url path: String, @QueryMap query: Map<String,String> = emptyMap(), @Body body: JsonObject = JsonObject())
    @DELETE suspend fun delete(@Url path: String)
    @Multipart @PUT("api/v1/content/unidades/{id}/imagen") suspend fun uploadUnitImage(@Path("id") id: Int, @Part imagen: okhttp3.MultipartBody.Part): UnitInfo

}
