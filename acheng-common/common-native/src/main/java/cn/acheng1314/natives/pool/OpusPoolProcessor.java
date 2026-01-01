/*package cn.acheng1314.natives.pool;


import cn.acheng1314.natives.components.NativeLoader;
import cn.acheng1314.natives.listener.OpusListener;
import com.score.rahasak.utils.OpusDecoder;
import com.score.rahasak.utils.OpusEncoder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
@Slf4j
@AllArgsConstructor
@ConditionalOnClass(NativeLoader.class)
public class OpusPoolProcessor {

    public static final int rate = 16000;

    public static final int channel = 1;

    public static final int frameSize = 960;

    @Async("opusExecutor")
    public void decodeOpus(byte[] bytes, OpusListener listener) {
        OpusDecoder decoder = new OpusDecoder();
        decoder.init(rate, channel);
        try {
            byte[] outBuf = new byte[frameSize * 2];
            decoder.decode(bytes, outBuf, frameSize);
            listener.doing(outBuf);
            decoder.close();
        } catch (Exception e) {
            log.error("opus解码 -> 解码异常：", e);
            decoder.close();
            decodeOpus(bytes, listener);
        }
    }

    @Async("opusExecutor")
    public void encodeOpus(byte[] bytes, OpusListener listener) {
        encodeOpus(new ByteArrayInputStream(bytes), listener);
    }

    @Async("opusExecutor")
    public void encodeOpus(InputStream input, OpusListener listener) {
        OpusEncoder encoder = new OpusEncoder();
        encoder.init(rate, channel, OpusEncoder.OPUS_APPLICATION_VOIP);

        byte[] readData = new byte[frameSize * 2];
        byte[] encBuf = new byte[1024];
        int len = 0;
        int frameFlag = 1;

        listener.start();

        try {
            while ((len = input.read(readData)) != -1) {
                int encoded = encoder.encode(readData, frameSize, encBuf);
                byte[] temp = new byte[encoded];
                System.arraycopy(encBuf, 0, temp, 0, encoded);
                listener.doing(temp);
            }
        } catch (IOException e) {
            log.error("opus编码 -> 编码异常：", e);
            encoder.close();
        }

        listener.end();
    }
}
*/