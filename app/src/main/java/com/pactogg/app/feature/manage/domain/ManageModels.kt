package com.pactogg.app.feature.manage.domain

/** Modelos de la gestión (spec PL-16). Solo lo que se muestra: sin correos ni datos de otras personas. */
data class Membership(val role: String, val points: Int)

data class GroupSettingsInfo(val name: String, val inviteCode: String, val inviteActive: Boolean, val jurors: Int,
    val ownerId: String = "")

data class MemberRow(val userId: String, val nickname: String, val role: String, val points: Int)

data class PointsMovement(val id: String, val type: String, val amount: Int, val balanceAfter: Int,
    val refType: String, val createdAt: String)

data class MyPoints(val balance: Int, val movements: List<PointsMovement>)

data class PointsRankRow(val position: Int, val userId: String, val nickname: String, val points: Int)

data class AuditRow(val id: String, val action: String, val actor: String, val entityType: String,
    val createdAt: String)

data class ReportRow(val id: String, val targetType: String, val targetId: String, val reason: String,
    val details: String?, val status: String)

data class PublicProfile(val id: String, val nickname: String, val completed: Int, val cheated: Int,
    val streak: Int, val trophies: Int, val wordIndex: Int)

data class Achievement(val name: String, val description: String, val earnedAt: String)

data class PushPreferences(val retos: Boolean, val votos: Boolean, val torneos: Boolean, val compromisos: Boolean)

data class CommitmentDetail(val id: String, val description: String, val game: String, val status: String,
    val debtor: String, val creditor: String)

data class BracketMatch(val round: Int, val position: Int, val first: String?, val second: String?,
    val firstScore: Int?, val secondScore: Int?, val status: String)

data class InviteResult(val invited: Int, val skipped: Int, val code: String)

data class GroupTournament(val id: String, val game: String, val status: String, val scheduledAt: String)

data class ContractEdit(val game: String, val condition: String, val reward: String, val bond: Int)

/** Valores que acepta la API. */
object ManageRules {
    val Roles = setOf("admin", "member")
    val ReportActions = setOf("dismiss", "remove_content")
    val ContentTypes = setOf("evidence", "comment")
    val TournamentSizes = setOf(4, 8, 16)
    val IdPattern = Regex("[a-f0-9]{24}")

    fun groupName(value: String) = value.trim().length in 2..40
    fun reason(value: String) = value.trim().length in 5..140
    fun password(value: String) = value.length in 12..128
    fun game(value: String) = value.trim().length in 1..60
    fun contract(edit: ContractEdit) = game(edit.game) && edit.condition.trim().length in 1..280 &&
        edit.reward.trim().length in 3..80 && edit.bond in 0..10000
}
