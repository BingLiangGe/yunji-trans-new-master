package cn.acheng1314.yunji.core

import acheng1314.cn.util.okhttp.HttpMethod
import acheng1314.cn.util.okhttp.OkUtil
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.slf4j.LoggerFactory
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

abstract class AbstractWsClient : WebSocketListener() {

    private val log = LoggerFactory.getLogger(this::class.java)

    private val preLimit = 3
    private var url: String? = null
    private var webSocket: WebSocket? = null
    private var isCon: Boolean? = null
    private var isCore = false
    private var auth: String? = null

    protected var threadExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    protected open fun init(url: String?, auth: String?, isCore: Boolean) {
        this.url = url
        this.auth = auth
        this.isCore = isCore
        webSocket = OkUtil.instance(url)
                .method(HttpMethod.WS)
                .header("authentication", auth)
                .initPingWs(this)
    }

    protected open fun close() {
        if (null != webSocket) {
            if (webSocket!!.close(1001, "close")) {
                webSocket!!.cancel()
            }
        }
        log.info("OkWebSocket AbstractClient -> 关闭连接")
    }

    open fun send(text: String) {
        threadExecutor.submit {
            webSocket!!.send(text)
        }
    }

    open fun send(bytes: ByteString) {
        threadExecutor.submit {
            webSocket!!.send(bytes)
        }
    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        log.info("【云集翻译平台】-> 连接就绪")
        isCon = true
    }

    abstract override fun onMessage(webSocket: WebSocket, text: String)

    abstract override fun onMessage(webSocket: WebSocket, byteString: ByteString)

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        isCon = false
        webSocket.cancel()
        webSocket.close(1001, "client close")
        log.error("[云集翻译平台] -> onClosing！code = {}，reason = {}", code, reason)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        isCon = false
        webSocket.cancel()
        webSocket.close(1001, "client close")
        log.error("[云集翻译平台] -> onClosed！code = {}，reason = {}", code, reason)
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        isCon = false
        webSocket.cancel()
        webSocket.close(1001, "client close")
        log.error("[云集翻译平台] -> 链接异常！code = {}，reason = {}", response?.code(), t.message)
        super.onFailure(webSocket, t, response)
    }

    open fun checkCon() {
        if (!isCon!!) {
            init(url, auth, isCore)
        }
    }

    /**
     * 用户检查是否为核心链接，扩展链接可能会被删除
     *
     * @return
     */
    open fun getIsCore(): Boolean {
        return isCore
    }


}