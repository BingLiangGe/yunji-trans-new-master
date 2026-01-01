package cn.acheng1314.yunji.pool

import cn.acheng1314.yunji.bean.*
import cn.acheng1314.yunji.bean.AuthResult.AuthDataBean
import cn.acheng1314.yunji.core.AbstractWsPool
import cn.acheng1314.yunji.core.Observer
import cn.acheng1314.yunji.core.YunjiWsWsClientImpl
import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import okio.ByteString
import org.slf4j.LoggerFactory
import java.nio.ByteBuffer


class YunjiWsPool
/**
 * 抽象的ws链接池
 *
 * @param keepAliveTime   保活时间，单位 秒
 * @param corePoolSize    核心链接数
 * @param maximumPoolSize 最大连接数
 */
(val keepAliveTime: Long, val corePoolSize: Int, val maximumPoolSize: Int, val wsUrl: String, authBean: AuthDataBean, val ob: Observer<Any>)
    : AbstractWsPool<YunjiWsWsClientImpl>(keepAliveTime, corePoolSize, maximumPoolSize), PoolAction {

    private val log = LoggerFactory.getLogger(this::class.java)

    private var auth: AuthDataBean? = authBean

    init {
        //开启链接
        prestartAllCoreWs()
    }

    override fun refreshAuth(authBean: AuthDataBean){
        this.auth = authBean
        log.info("refreshAuth:{}", auth!!.authentication)
    }


    override fun initWs(isCore: Boolean): YunjiWsWsClientImpl {
        log.info("initWs:{}", auth!!.authentication)
        return YunjiWsWsClientImpl(wsUrl, auth!!.authentication, isCore, ob)
    }


    override fun binaryStart(seq: String, json: String) {
        //获取连接
        bind(seq)?.run {
            checkCon()
            val parseObject = JSON.parseObject(json)
            parseObject["isBinary"] = true
            this.send(parseObject.toJSONString())
        }
    }

    override fun binaryDoing(seq: String, byteArray: ByteArray) {
        //获取连接
        bind(seq)?.run {
            checkCon()
            this.send(ByteString.of(ByteBuffer.wrap(byteArray)))
        }
    }

    override fun asrStart(dto: AsrStart) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(dto.toJsonString())
        }
    }

    override fun asrDoing(dto: AsrDoing) {
        //获取连接
        bind(dto.seq)?.run { this.send(JSONObject.toJSONString(dto)) }
    }

    override fun asrEnd(dto: AsrEnd) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(dto.toJsonString())
        }
    }

    override fun atsStart(dto: AtsStart) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(dto.toJsonString())
        }
    }

    override fun atsDoing(dto: AtsDoing) {
        //获取连接
        bind(dto.seq)?.run { this.send(JSONObject.toJSONString(dto)) }
    }

    override fun atsEnd(dto: AtsEnd) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
            release(dto.seq)
        }
    }

    override fun atStart(dto: AtStart) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(dto.toJsonString())
        }
    }

    override fun tt(dto: TtDTO) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
            release(dto.seq)
        }
    }

    override fun ts(dto: TsDTO) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
            release(dto.seq)
        }
    }

    override fun tts(dto: TtsDTO) {
        //获取连接
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
            release(dto.seq)
        }
    }

    override fun rAsrStart(dto: RasrStartDTO) {
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
        }
    }

    override fun rAsrDoing(seq: String, byteArray: ByteArray) {
        bind(seq)?.run {
            checkCon()
            //log.info("rasr上送数据:{}", byteArray.size)
            this.send(ByteString.of(ByteBuffer.wrap(byteArray)))
        }
    }

    override fun rAsrEnd(dto: RasrEndDTO) {
        bind(dto.seq)?.run {
            checkCon()
            this.send(JSONObject.toJSONString(dto))
        }
    }

}
