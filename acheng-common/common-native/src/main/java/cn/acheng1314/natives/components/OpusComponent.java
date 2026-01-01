package cn.acheng1314.natives.components;

import cn.acheng1314.natives.listener.OpusListener;
import lombok.extern.slf4j.Slf4j;
import net.labymod.opus.OpusCodec;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class OpusComponent {

    static {
        try {
            NativeLoader.loader("natives");
        } catch (IOException | ClassNotFoundException e) {
            log.info("加载动态连接库出错：", e);
        }
    }

    public static byte[] decode(byte[] bytes) {
        log.info("opus服务 -> 解码开始，长度：{}", bytes.length);
        OpusCodec codec = OpusCodec.createDefault();
        byte[] data = new byte[bytes.length];
        InputStream input = new ByteArrayInputStream(bytes);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            int len = 0;
            while ((len = input.read(data)) != -1) {
                //Encoding PCM data chunk
                byte[] encode = codec.decodeFrame(data);
                out.write(encode);
            }
            byte[] array = out.toByteArray();
            out.flush();
            out.close();
            return array;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                input.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 解码，回调返回
     *
     * @param bytes
     * @param listener
     * @param isCompress 是否压缩
     */
    public static void notify(byte[] bytes, OpusListener listener, Boolean isCompress) {
        ByteArrayInputStream input = new ByteArrayInputStream(bytes);
        OpusCodec codec = OpusCodec.createDefault();

        //byte[] data = new byte[bytes.length];
        byte[] data = new byte[1024];

        if (Boolean.TRUE.equals(isCompress)) {
            data = new byte[codec.getChannels() * codec.getFrameSize() * 2];
        }

        int len = 0;

        listener.start();

        try {
            while ((len = input.read(data)) != -1) {
                if (Boolean.TRUE.equals(isCompress)) {
                    byte[] decoded = codec.encodeFrame(data);
                    listener.doing(decoded);
                } else {
                    listener.doing(data);
                }
            }
        } catch (IOException e) {
            log.info("opus编码 -> 编码异常：", e);
        }

        listener.end();

        codec.destroy();
    }
}
