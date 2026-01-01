package cn.acheng1314.yunji.pool

import cn.acheng1314.yunji.bean.*

/**
 * 链接池 操作接口
 */
interface PoolAction {

    /**
     * binary
     */
    fun binaryStart(seq: String, json: String)
    fun binaryDoing(seq: String, byteArray: ByteArray)

    /**
     * ASR
     */
    fun asrStart(dto: AsrStart)
    fun asrDoing(dto: AsrDoing)
    fun asrEnd(dto: AsrEnd)

    /**
     * ATS
     */
    fun atsStart(dto: AtsStart)
    fun atsDoing(dto: AtsDoing)
    fun atsEnd(dto: AtsEnd)

    /**
     * AT
     */
    fun atStart(dto: AtStart)

    /**
     * TT 接口
     */
    fun tt(dto: TtDTO)

    /**
     * TT + TTS组合接口
     */
    fun ts(dto: TsDTO)

    /**
     * TTS接口
     */
    fun tts(dto: TtsDTO)

    /**
     * 实时翻译
     */
    fun rAsrStart(dto: RasrStartDTO)
    fun rAsrDoing(seq: String, byteArray: ByteArray)
    fun rAsrEnd(dto: RasrEndDTO)
    fun refreshAuth(authBean: AuthResult.AuthDataBean)
}