package io.github.escosis.hwtfaceswap.ui

import io.github.escosis.hwtfaceswap.protocol.DeviceRefusal

/**
 * 将已知的设备拒绝和协议数据异常转换为可读提示。
 * 不把未解释的码说成容量问题，也不把无法解析的回包当作成功。
 */
object OperationFailureText {
    @JvmStatic
    fun forReason(reason: String): String? {
        if (reason.contains("WIRE_FACE_LIST_OVERLONG_TEXT")) {
            return "手表返回的表盘编号或版本过长，无法确认本次操作结果。请在手表上核对后再操作。"
        }
        if (reason.contains("LEGACY_BR_APP_ENVELOPE_UNSUPPORTED")) {
            return "手表返回了腕镜尚不能解析的旧式应用层加密回包，未确认本次操作结果。请重新连接后核对列表。"
        }
        // 界面拿到的可能是操作摘要而非裸码串；两种情况都要能识别已知码。
        val trailing = DeviceRefusal.codeOf(reason)
        val code = if (DeviceRefusal.known(trailing)) trailing else DeviceRefusal.knownCodeIn(reason)
        return when {
            DeviceRefusal.limited(code) -> "手表表盘/文件数量已达上限。请先在手表上删除一个不用的表盘，再刷新列表重试（也可清理手表里的音乐）。"
            DeviceRefusal.noSpace(code) -> "手表存储空间不足。请清理表盘或音乐，再刷新列表重试。"
            else -> null
        }
    }
}