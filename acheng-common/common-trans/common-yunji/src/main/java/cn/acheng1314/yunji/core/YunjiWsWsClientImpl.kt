package cn.acheng1314.yunji.core

import okhttp3.WebSocket
import okio.ByteString
import org.slf4j.LoggerFactory

class YunjiWsWsClientImpl(url: String?, auth: String?, isCore: Boolean, private val observer: Observer<Any>) : AbstractWsClient() {
    private val log = LoggerFactory.getLogger(this::class.java)

    private lateinit var subject: Subject

    override fun onMessage(webSocket: WebSocket, text: String) {
        threadExecutor.submit {
            subject.setMsg(text)
        }
    }

    override fun onMessage(webSocket: WebSocket, byteString: ByteString) {
    }

    init {
        init(url, auth, isCore)
        subject = Subject().apply {
            this.attach(observer)
        }
    }


}