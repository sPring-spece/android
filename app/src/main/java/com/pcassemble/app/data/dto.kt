package com.pcassemble.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/** 与后端 schema 对应的 DTO（字段名对齐后端 snake_case） */

// ---------- 认证 ----------
@Serializable
data class RegisterRequest(val username: String, val password: String, val nickname: String? = null)

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class UserOut(
    val id: Int,
    val username: String,
    val nickname: String? = null,
    val avatar: String? = null,
    val phone: String? = null,
)

@Serializable
data class Token(val access_token: String, val token_type: String = "bearer", val user: UserOut)

// ---------- 配件 ----------
@Serializable
data class PartOut(
    val id: Int,
    val type: String,
    val name: String,
    val brand: String? = null,
    val price: Double,
    val image: String? = null,
    val power_consumption: Int = 0,
    val specs: JsonObject? = null,
    val specs_full: JsonObject? = null,
    // ---- 门店零售字段（库存/质保/定价区间）----
    val stock: Int = 0,
    val warranty_months: Int? = null,
    val price_min: Double? = null,
    val price_max: Double? = null,
    val sales: Int = 0,
) {
    fun specText(key: String): String? = specs?.get(key)?.jsonPrimitive?.contentOrNull
}

@Serializable
data class PartListOut(val total: Int, val page: Int, val page_size: Int, val items: List<PartOut>)

// ---------- 装机方案 ----------
@Serializable
data class ConfigPartOut(
    val part_type: String,
    val part_name: String,
    val part_brand: String? = null,
    val part_price: Double,
    val part_power: Int = 0,
    val part_specs: JsonObject? = null,
    val part_image: String? = null,
)

@Serializable
data class ConfigOut(
    val id: Int,
    val name: String,
    val level: String = "mainstream",
    val level_text: String? = null,
    val description: String? = null,
    val price: Double,
    val sales: Int = 0,
    val is_official: Int = 0,
    val image: String? = null,
    val parts: List<ConfigPartOut> = emptyList(),
)

@Serializable
data class ConfigListOut(val total: Int, val page: Int, val page_size: Int, val items: List<ConfigOut>)

// ---------- 选配校验 / 分享 / 推荐 ----------
@Serializable
data class ValidatePartIn(
    val part_id: Int? = null,
    val type: String,
    val name: String = "",
    val price: Double = 0.0,
    val power_consumption: Int = 0,
    val specs: JsonObject? = null,
    val image: String? = null,  // 仅客户端本地展示用，后端会忽略
)

@Serializable
data class ValidateRequest(val parts: List<ValidatePartIn>)

@Serializable
data class IssueOut(
    val code: String,
    val level: String,
    val message: String,
    val parts: List<String> = emptyList(),
)

@Serializable
data class ValidateResponse(val total_price: Double, val total_power: Int, val issues: List<IssueOut>)

@Serializable
data class ConfigShareRequest(
    val name: String,
    val level: String = "mainstream",
    val description: String? = null,
    val parts: List<ValidatePartIn>,
)

@Serializable
data class RecommendNote(
    val part_type: String,
    val name: String? = null,
    val note: String? = null,
)

@Serializable
data class RecommendResponse(
    val parts: List<ValidatePartIn> = emptyList(),
    val total_price: Double = 0.0,
    val total_power: Int = 0,
    val issues: List<IssueOut> = emptyList(),
    // ---- 用途感知智能推荐（可选） ----
    val use: String? = null,
    val use_label: String? = null,
    val note: String? = null,
    val per_part: List<RecommendNote>? = null,
)

// ---------- 订单 ----------
@Serializable
data class OrderPartIn(
    val part_id: Int? = null,
    val type: String,
    val name: String,
    val price: Double = 0.0,
    val power_consumption: Int = 0,
    val specs: JsonObject? = null,
    val image: String? = null,  // 仅客户端本地展示用，后端会忽略
)

@Serializable
data class ReceiverIn(val name: String, val phone: String, val address: String)

@Serializable
data class OrderCreate(val parts: List<OrderPartIn>, val receiver: ReceiverIn, val remark: String? = null)

@Serializable
data class OrderItemOut(
    val part_id: Int? = null,
    val part_type: String,
    val part_name: String,
    val part_brand: String? = null,
    val part_price: Double,
    val part_power: Int = 0,
)

@Serializable
data class OrderOut(
    val id: Int,
    val order_no: String,
    val total_price: Double,
    val receiver_name: String,
    val receiver_phone: String,
    val receiver_address: String,
    val remark: String? = null,
    val status: String,
    val create_time: String,
    val pay_time: String? = null,
    val ship_time: String? = null,
    val complete_time: String? = null,
    val cancel_time: String? = null,
    val items: List<OrderItemOut> = emptyList(),
)

@Serializable
data class OrderListOut(val total: Int, val page: Int, val page_size: Int, val items: List<OrderOut>)

// ---------- 收藏 ----------
@Serializable
data class FavoriteOut(val id: Int, val create_time: String, val config: ConfigOut)

@Serializable
data class FavoriteListOut(val total: Int, val page: Int, val page_size: Int, val items: List<FavoriteOut>)

// ---------- 社区 ----------
@Serializable
data class PostCreate(val title: String, val content: String)

@Serializable
data class CommentCreate(val content: String)

@Serializable
data class CommentOut(
    val id: Int,
    val user_id: Int,
    val author_nickname: String? = null,
    val content: String,
    val create_time: String,
)

@Serializable
data class PostOut(
    val id: Int,
    val user_id: Int,
    val author_nickname: String? = null,
    val title: String,
    val content: String,
    val view_count: Int = 0,
    val create_time: String,
    val update_time: String,
    val comments: List<CommentOut> = emptyList(),
)

@Serializable
data class PostListOut(val total: Int, val page: Int, val page_size: Int, val items: List<PostOut>)

// ---------- 咨询 ----------
@Serializable
data class ConsultationCreate(
    val content: String,
    val contact: String? = null,
    val appointment_date: String? = null,
)

@Serializable
data class ConsultationOut(
    val id: Int,
    val user_id: Int,
    val content: String,
    val contact: String? = null,
    val appointment_date: String? = null,
    val status: String,
    val reply: String? = null,
    val reply_time: String? = null,
    val create_time: String,
)

@Serializable
data class ConsultationListOut(val total: Int, val page: Int, val page_size: Int, val items: List<ConsultationOut>)

// ---------- 替代配件推荐 ----------
@Serializable
data class AlternativeRequest(
    val target_type: String,
    val parts: List<ValidatePartIn> = emptyList(),
    val limit: Int = 5,
    val brand: String? = null,
    val replace_price: Double? = null,
)

@Serializable
data class AlternativeResponse(
    val target_type: String,
    val total_candidates: Int = 0,
    val compatible_count: Int = 0,
    val items: List<PartOut> = emptyList(),
    val note: String? = null,
)

// ---------- 装机工单（门店服务线）----------
@Serializable
data class WorkOrderNodeOut(
    val id: Int,
    val node_type: String,
    val title: String? = null,
    val description: String? = null,
    val photos: List<String>? = null,
    val operator_type: String = "technician",
    val operator_id: Int? = null,
    val operator_name: String? = null,
    val create_time: String,
)

@Serializable
data class WorkOrderOut(
    val id: Int,
    val order_id: Int,
    val store_id: Int? = null,
    val technician_id: Int? = null,
    val status: String,
    val remark: String? = null,
    val expected_finish_time: String? = null,
    val finish_time: String? = null,
    val deliver_time: String? = null,
    val create_time: String,
    val update_time: String? = null,
    val nodes: List<WorkOrderNodeOut> = emptyList(),
)

// ---------- 消息模块 ----------
@Serializable
data class ConversationOut(
    val id: Int,
    val user_id: Int,
    val technician_id: Int,
    val peer_name: String,
    val work_order_id: Int? = null,
    val last_message: String? = null,
    val last_message_time: String? = null,
    val unread_count: Int = 0,
    val create_time: String? = null,
)

@Serializable
data class MessageOut(
    val id: Int,
    val conversation_id: Int,
    val sender_type: String,
    val sender_id: Int,
    val content: String,
    val is_read: Int = 0,
    val create_time: String? = null,
)

@Serializable
data class ConversationCreateRequest(
    val technician_id: Int,
    val work_order_id: Int? = null,
)

@Serializable
data class MessageRequest(val content: String)

// ---------- 错误 ----------
@Serializable
data class ApiError(val detail: String? = null)
