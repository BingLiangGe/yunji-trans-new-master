package cn.acheng1314.opus;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.opus.loader.NativeLoader;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

@Slf4j
public class OpusService {

    private OpusNative opusNative = new OpusNative();

    private OpusFactory opusFactory = OpusFactory.getDefault();

    @PostConstruct
    public void load() {
//        NativeLoader loader = new NativeLoader();
    }


    public void init() {
        log.info("opus初始化");
        opusNative.initParam(opusFactory);
    }

    public void destroy() {
        opusNative.release();
    }

    public byte[] encode(String seq, byte[] pcm) {
        return opusNative.encode(seq, pcm, opusFactory.getCodecModelType().getFrameSize());
    }

    public byte[] decode(String seq, byte[] opus) {
        int frameSize = opusFactory.getCodecModelType().getFrameSize();
        log.info("解码扇区：{}", frameSize);
        return opusNative.decode(seq, opus, frameSize);
    }

    public int initEncoder(String seq) {
        return opusNative.encoderInit(seq);
    }

    public int initDecoder(String seq) {
        return opusNative.decoderInit(seq);
    }

    public void releaseEncoder(String seq) {
        opusNative.encoderRelease(seq);
    }

    public void releaseDecoder(String seq) {
        opusNative.decoderRelease(seq);
    }


    public static void main(String[] args) throws Exception {
        NativeLoader loader = new NativeLoader();
        OpusNative opusNative = new OpusNative();
        OpusFactory opusFactory = OpusFactory.getDefault();

        opusNative.initParam(opusFactory);

        String seq = "/Users/Cheng/Downloads/test.pcm";

        int i = opusNative.encoderInit(seq);
        int a = opusNative.decoderInit(seq);
        System.out.println("打印创建opus编码的结果：" + i);
        System.out.println("打印创建opus解码的结果：" + a);

        byte[] total = FileUtil.file2byte("/Users/Cheng/Downloads/test.pcm");

        List<byte[]> allEncode = new LinkedList<>();

        byte[] tmp = new byte[320];
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(total);
        System.out.println("打印扇区大小：" + opusFactory.getCodecModelType().getFrameSize());
        while (-1 != byteArrayInputStream.read(tmp)) {
            byte[] encode = opusNative.encode(seq, tmp, opusFactory.getCodecModelType().getFrameSize());
            System.out.println("打印编码opus的结果长度：" + encode.length);
            allEncode.add(encode);
        }

//        opusNative.encoderRelease(seq);
//        opusNative.decoderRelease(seq);


        for (int j = 0; j < 100; j++) {
            int finalJ = j;
            new Thread(() -> {
                List<byte[]> allDecode = new LinkedList<>();
                String seq1 = String.format("%s%s", seq, finalJ);

                opusNative.decoderInit(seq1);

                Iterator<byte[]> iterator = allEncode.iterator();
                try {
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    do {
                        byte[] next = iterator.next();
                        byte[] decode = opusNative.decode(seq1, next, opusFactory.getCodecModelType().getFrameSize());
                        try {
                            if (null != decode && decode.length > 0)
                                allDecode.add(decode);
                            System.out.println("打印AAAA====opus的结果长度：" + decode.length);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } while (iterator.hasNext());
                    for (int i1 = 0; i1 < allDecode.size(); i1++) {
                        System.out.println(String.format("输出：%s", Byte2StringUtil.byteArrayToHexString(allDecode.get(i1))));
                        outputStream.write(allDecode.get(i1));
                    }

                    System.out.println("打印合并文件：");
//            FileUtil.bytes2File(outputStream.toByteArray(), "/Users/Cheng/Downloads/test.pcm.pcm");
                    FileUtil.bytes2File(Pcm2Wav.parse(outputStream.toByteArray(), opusFactory.getCodecModelType().getRate()), String.format("/Users/Cheng/Downloads/test--%s.pcm.pcm.wav", finalJ));
                    byteArrayInputStream.close();
                    outputStream.flush();
                    outputStream.close();
//                    opusNative.decoderRelease(seq1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }

        while (true) {

        }
    }


}
