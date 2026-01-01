package cn.acheng1314.yunji.bean

import com.alibaba.fastjson.JSONObject


/**
 * at请求包装
 */
data class AtStart(var flag: String, var from: Int, var to: Int, var asrFormat: String, var seq: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

/**
 * asr请求包装
 */
data class AsrStart(var flag: String, var from: Int, var format: String, var seq: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class AsrEnd(var flag: String, var seq: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class AsrDoing(var flag: String, var seq: String, var data: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class AtsStart(var from: Int, var to: Int, var flag: String, var asrFormat: String, var ttsFormat: String, var seq: String, var returnDataType: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class AtsDoing(var flag: String, var seq: String, var data: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class AtsEnd(var flag: String, var seq: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class TsDTO(var seq: String, var data: String, var from: Int, var to: Int, var ttsFormat: String, var returnDataType: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class TtsDTO(var data: String, var seq: String, var format: String, var to: Int, var returnDataType: String, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class TtDTO(var data: String, var seq: String, var from: Int, var to: Int, var action: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class RasrStartDTO(var seq: String, var from: Int, var to: Int?, var action: String, var asrFormat: String, var flag: String, var ext: String?) {
    fun toJsonString() = JSONObject.toJSONString(this)
}

data class RasrEndDTO(var seq: String, var action: String, var flag: String) {
    fun toJsonString() = JSONObject.toJSONString(this)
}