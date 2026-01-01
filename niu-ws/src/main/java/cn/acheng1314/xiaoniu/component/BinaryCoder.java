package cn.acheng1314.xiaoniu.component;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 服务器下发消息前置编码处理器
 */
@Component
public class BinaryCoder {

    /**
     * 数据格式： |消息头|消息内容| <br/>
     * 消息头：TLV格式（type,LowLength,HighLength,Value）
     * 最大可传输的body为65535字节总量
     *
     * @param type 必须是正整数，并且是1-127(包含1-127)的数字
     * @param seq  请求的唯一标识
     * @param body 内容字节流
     * @return
     */
    public byte[] encode(int type, String seq, byte[] body) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] seqBytes = seq.getBytes(StandardCharsets.UTF_8);
        if (seqBytes.length > 127) throw new IllegalArgumentException("请求唯一标识长度超限！");
        byte[] header = createHeader((byte) type, body.length, seqBytes.length);
        try {
            out.write(header);
            out.write(seqBytes);
            out.write(body);
            return out.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                out.flush();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        throw new IllegalArgumentException("编码失败！");
    }

    /**
     * 消息解码
     *
     * @param bytes
     * @return
     */
    public BinaryDecoderModel decode(byte[] bytes) {
        //消息体不足2位，内容存在问题
        int HEADER_LENGTH = 4;
        if (bytes.length < HEADER_LENGTH) throw new IllegalArgumentException("内容不足4位字节。无法识别内容头。");

        //请求类型
        byte type = bytes[0];

        //获取内容长度
        byte[] body = new byte[getContentLength(bytes[1], bytes[2])];

        //获取seq长度
        byte[] seqBytes = new byte[bytes[3]];

        //输出seq信息
        int l = 0;
        for (int i = HEADER_LENGTH; i < HEADER_LENGTH + seqBytes.length; ++i) {
            seqBytes[l] = bytes[i];
            ++l;
        }

        //输出value信息
        l = 0;
        for (int i = HEADER_LENGTH + seqBytes.length; i < bytes.length; ++i) {
            body[l] = bytes[i];
            ++l;
        }

        return new BinaryDecoderModel(type, new String(seqBytes), body);
    }

    /**
     * 创建消息头，结构为 TL格式（type,LowLength,HighLength）
     * 第一字节为消息类型
     * 第二为消息内容低位长度
     * 第三为消息内容高位长度
     * 第四为seq唯一标识长度
     */
    private byte[] createHeader(byte type, int length, int seqLength) {
        byte[] header = new byte[4];
        header[0] = type;
        header[1] = (byte) (length & 0xff);
        header[2] = (byte) ((length >> 8) & 0xff);
        header[3] = (byte) (seqLength & 0xff);
        return header;
    }

    /**
     * 解析消息体长度
     * 最大消息长度为2个字节表示的长度，即为65535
     *
     * @param lv 低位1字节消息长度
     * @param hv 高位1字节消息长度
     * @return 消息的真实长度
     */
    private int getContentLength(byte lv, byte hv) {
        //Java 总是把 byte 当做有符处理；我们可以通过将其和 0xFF 进行二进制与得到它的无符值
        int l = (lv & 0xff);
        int h = (hv & 0xff);
        return l | h << 8;
    }

    public static void main(String[] args) {
        String body = "111你好啊，我叫赛利亚！我是从天界来的凯丽！小明在学校吃饭，妈妈给他送了一瓶旺仔牛奶，小明高兴的眼泪都流出来了，妈妈问小明为什么哭，小明说我太幸福了！";
        BinaryCoder binaryCoder = new BinaryCoder();
        byte[] encode = binaryCoder.encode(5, "286736191896682496", body.getBytes(StandardCharsets.UTF_8));
        BinaryDecoderModel decode = binaryCoder.decode(encode);
        System.out.println(decode.getAction());
        System.out.println(decode.getSeq());
        System.out.println(new String(decode.getBody()));
    }
}
