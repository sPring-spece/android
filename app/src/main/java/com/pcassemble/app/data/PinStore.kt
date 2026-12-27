package com.pcassemble.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import java.security.SecureRandom
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pinDataStore by preferencesDataStore(name = "pin_store")

/**
 * 手势密码（6 位数字 PIN）的本地存储。
 *
 * <p>设计取舍：
 * 1. **只存哈希**：SHA-256(盐 + PIN)，与登录密码一样不落明文；
 * 2. **与后端无关**：真正的身份验证在服务端登录，PIN 只是本地二次锁——
 *    因此忘记 PIN 的正确出口是「退出登录」，而不是找后端重置；
 * 3. **默认不启用**：未设置 PIN 时 [isPinSet] 为 false，App 启动不拦截。
 */
class PinStore(private val context: Context) {

    private val hashKey = stringPreferencesKey("pin_hash")
    private val saltKey = stringPreferencesKey("pin_salt")
    private val failKey = intPreferencesKey("pin_fail_count")

    companion object {
        /** 任务书要求 6 位。 */
        const val PIN_LENGTH = 6

        /** 连续错误达到此次数后锁定，只能退出登录。 */
        const val MAX_FAILS = 5
    }

    /** 是否已设置 PIN（未设置则 App 启动不显示锁屏）。 */
    suspend fun isPinSet(): Boolean =
        context.pinDataStore.data.map { it[hashKey] != null }.first()

    /** 设置或修改 PIN：每次重新生成盐，避免相同 PIN 产生相同哈希。 */
    suspend fun setPin(pin: String) {
        require(pin.length == PIN_LENGTH && pin.all { it.isDigit() }) {
            "PIN 必须是 $PIN_LENGTH 位数字"
        }
        val salt = randomHex(16)
        context.pinDataStore.edit {
            it[saltKey] = salt
            it[hashKey] = sha256(salt + pin)
            it[failKey] = 0
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.pinDataStore.data.first()
        val salt = prefs[saltKey] ?: return false
        val expected = prefs[hashKey] ?: return false
        return sha256(salt + pin) == expected
    }

    /** 关闭手势密码（同时清空错误计数）。 */
    suspend fun clearPin() {
        context.pinDataStore.edit {
            it.remove(hashKey)
            it.remove(saltKey)
            it.remove(failKey)
        }
    }

    suspend fun failCount(): Int =
        context.pinDataStore.data.map { it[failKey] ?: 0 }.first()

    /** 记录一次错误，返回累计错误次数。 */
    suspend fun recordFailure(): Int {
        var count = 0
        context.pinDataStore.edit {
            count = (it[failKey] ?: 0) + 1
            it[failKey] = count
        }
        return count
    }

    suspend fun resetFailures() {
        context.pinDataStore.edit { it[failKey] = 0 }
    }

    private fun randomHex(bytes: Int): String {
        val buffer = ByteArray(bytes)
        SecureRandom().nextBytes(buffer)
        return buffer.toHex()
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).toHex()

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
