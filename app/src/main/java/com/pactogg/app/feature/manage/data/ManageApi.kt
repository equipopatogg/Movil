package com.pactogg.app.feature.manage.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

private const val Auth = "Authorization"

/** Respuesta `{ data, meta }` leída como JSON genérico: cada pantalla toma solo los campos que muestra. */
@Serializable
class ManageEnvelope(val data: JsonElement = JsonNull, val meta: JsonElement? = null)

/**
 * Spec PL-16 (2026-12-01): las operaciones de la API que la app todavía no usaba. Administración del grupo,
 * cuenta y seguridad, edición y cancelación de retos, evidencias, torneos, puntos, compromisos y moderación.
 */
@Suppress("TooManyFunctions")
interface ManageApi {
    // ---------------------------------------------------------------- Cuenta (USR-05, USR-07, DEV-03, ACH-04)
    @GET("api/v1/users/{id}")
    suspend fun publicProfile(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @GET("api/v1/users/{id}/achievements")
    suspend fun achievements(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @POST("api/v1/users/me/consent")
    suspend fun consent(@Header(Auth) bearer: String, @Body body: JsonObject): Response<ManageEnvelope>

    @GET("api/v1/devices/me/preferences")
    suspend fun pushPreferences(@Header(Auth) bearer: String): Response<ManageEnvelope>

    @PATCH("api/v1/devices/me/preferences")
    suspend fun updatePushPreferences(@Header(Auth) bearer: String, @Body body: JsonObject): Response<ManageEnvelope>

    // ---------------------------------------------------------------- Grupo (GRP-04..07, MEM-03..06)
    @PATCH("api/v1/groups/{id}")
    suspend fun updateGroup(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @GET("api/v1/groups/{id}")
    suspend fun group(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    /** MEM-07: el creador pasa el liderazgo; después puede salir. */
    @POST("api/v1/groups/{id}/owner")
    suspend fun transferOwner(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @DELETE("api/v1/groups/{id}")
    suspend fun deleteGroup(@Header(Auth) bearer: String, @Path("id") id: String): Response<Unit>

    @POST("api/v1/groups/{id}/invite-code/regenerate")
    suspend fun regenerateCode(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @PATCH("api/v1/groups/{id}/invite-code")
    suspend fun setCodeActive(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @GET("api/v1/groups/{id}/members/me")
    suspend fun myMembership(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @DELETE("api/v1/groups/{id}/members/me")
    suspend fun leaveGroup(@Header(Auth) bearer: String, @Path("id") id: String): Response<Unit>

    @PATCH("api/v1/groups/{id}/members/{uid}")
    suspend fun setRole(@Header(Auth) bearer: String, @Path("id") id: String, @Path("uid") uid: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @DELETE("api/v1/groups/{id}/members/{uid}")
    suspend fun removeMember(@Header(Auth) bearer: String, @Path("id") id: String,
        @Path("uid") uid: String): Response<Unit>

    @GET("api/v1/groups/{gid}/audit")
    suspend fun audit(@Header(Auth) bearer: String, @Path("gid") gid: String,
        @Query("limit") limit: Int = 30): Response<ManageEnvelope>

    @GET("api/v1/groups/{gid}/tournaments")
    suspend fun groupTournaments(@Header(Auth) bearer: String, @Path("gid") gid: String,
        @Query("limit") limit: Int = 20): Response<ManageEnvelope>

    // ---------------------------------------------------------------- Moderación (REP-02..04)
    @GET("api/v1/groups/{gid}/reports")
    suspend fun reports(@Header(Auth) bearer: String, @Path("gid") gid: String,
        @Query("status") status: String? = "open", @Query("limit") limit: Int = 30): Response<ManageEnvelope>

    @POST("api/v1/reports/{id}/resolve")
    suspend fun resolveReport(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @DELETE("api/v1/groups/{gid}/content/{type}/{id}")
    suspend fun removeContent(@Header(Auth) bearer: String, @Path("gid") gid: String, @Path("type") type: String,
        @Path("id") id: String): Response<Unit>

    // ---------------------------------------------------------------- Puntos y compromisos (PTS-01..03, COM-02)
    @GET("api/v1/groups/{gid}/points/me")
    suspend fun myPoints(@Header(Auth) bearer: String, @Path("gid") gid: String): Response<ManageEnvelope>

    @GET("api/v1/groups/{gid}/points/ranking")
    suspend fun pointsRanking(@Header(Auth) bearer: String, @Path("gid") gid: String): Response<ManageEnvelope>

    @GET("api/v1/points/movements/{id}")
    suspend fun movement(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @GET("api/v1/commitments/{id}")
    suspend fun commitment(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    // ---------------------------------------------------------------- Retos (CON-01 anidado, CON-04, CON-05, CON-09)
    @POST("api/v1/groups/{gid}/contracts")
    suspend fun repeatContract(@Header(Auth) bearer: String, @Path("gid") gid: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @PATCH("api/v1/contracts/{id}")
    suspend fun updateContract(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @DELETE("api/v1/contracts/{id}")
    suspend fun cancelContract(@Header(Auth) bearer: String, @Path("id") id: String,
        @Query("version") version: Int): Response<Unit>

    @POST("api/v1/contracts/{id}/cancel")
    suspend fun adminCancelContract(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @POST("api/v1/contracts/{id}/delete")
    suspend fun deleteContract(@Header(Auth) bearer: String, @Path("id") id: String): Response<Unit>

    // ---------------------------------------------------------------- Evidencias (EVI-04..06)
    @PUT("api/v1/contracts/{id}/evidence/{eid}")
    suspend fun replaceEvidenceLink(@Header(Auth) bearer: String, @Path("id") id: String, @Path("eid") eid: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @Multipart
    @PUT("api/v1/contracts/{id}/evidence/{eid}")
    suspend fun replaceEvidencePhoto(@Header(Auth) bearer: String, @Path("id") id: String,
        @Path("eid") eid: String, @Part("type") type: RequestBody,
        @Part file: MultipartBody.Part): Response<ManageEnvelope>

    @DELETE("api/v1/evidence/{eid}")
    suspend fun deleteEvidence(@Header(Auth) bearer: String, @Path("eid") eid: String): Response<Unit>

    @POST("api/v1/evidence/{eid}/save-fame")
    suspend fun saveInFame(@Header(Auth) bearer: String, @Path("eid") eid: String): Response<ManageEnvelope>

    // ---------------------------------------------------------------- Torneos (TOR-04, TOR-05, TOR-09, MAT-01)
    @PATCH("api/v1/tournaments/{id}")
    suspend fun updateTournament(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @POST("api/v1/tournaments/{id}/cancel")
    suspend fun cancelTournament(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>

    @POST("api/v1/tournaments/{id}/invite")
    suspend fun inviteGroups(@Header(Auth) bearer: String, @Path("id") id: String,
        @Body body: JsonObject): Response<ManageEnvelope>

    @GET("api/v1/tournaments/{id}/bracket")
    suspend fun bracket(@Header(Auth) bearer: String, @Path("id") id: String): Response<ManageEnvelope>
}
