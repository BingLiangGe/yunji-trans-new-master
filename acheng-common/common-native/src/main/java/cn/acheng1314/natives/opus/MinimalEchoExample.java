package cn.acheng1314.natives.opus;

import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.natives.components.NativeLoader;
import com.alibaba.fastjson.JSONObject;
import net.labymod.opus.OpusCodec;
import net.labymod.opus.ResponseWrap;

import javax.sound.sampled.*;
import java.io.*;

public class MinimalEchoExample {
    private static AudioFormat format =
            new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, 16000, 16, 1, 2, 960, false);


    public static void parse(byte[] bytes, String target) throws Exception {
        float sampleRate = 16000;
        int sampleSizeInBits = 16;
        int channels = 1;
        boolean signed = true;
        boolean bigEndian = false;
        AudioFormat af = new AudioFormat(sampleRate, sampleSizeInBits, channels, signed, bigEndian);
        FileOutputStream out = new FileOutputStream(new File(target));
        AudioInputStream audioInputStream = new AudioInputStream(new ByteArrayInputStream(bytes), af, bytes.length);
        AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, out);
        audioInputStream.close();
        out.flush();
        out.close();
    }

    public static void main(String[] args) throws LineUnavailableException {
        try {
            NativeLoader.loader("natives");
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        OpusCodec codec = OpusCodec.createDefault();
//
//        List<byte[]> byteList = new ArrayList<>();
//
//        byte[] data = new byte[codec.getChannels() * codec.getFrameSize() * 2];
//
//        try {
//            byte[] bytes = FileUtil.file2byte("D:\\123.pcm");
//            System.out.println("源文件长度为" + bytes.length);
//            InputStream input = new ByteArrayInputStream(bytes);
//
//            ByteArrayOutputStream out = new ByteArrayOutputStream();
//
//            int len = 0;
//            byte[] readData = new byte[2048];
//            while ((len = input.read(data)) != -1) {
//                //Encoding PCM data chunk
//                byte[] encode = codec.encodeFrame(data);
//                byteList.add(encode);
//                out.write(encode);
//            }
//            readData = out.toByteArray();
//            System.out.println("输出文件长度为：" + readData.length);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//

        //Decoding PCM data chunk
//        byte[] decoded = codec.decodeFrame(encode);

        try {

            String execute = OkUtil.instance("http://192.168.0.200:5666/trans/uploadPCM")
                    .method(HttpMethod.POST)
                    .params("file", new File("D:\\123.pcm"))
                    .isMultiPart()
                    .execute();

            System.out.println(execute);
            ResponseWrap wrap = JSONObject.parseObject(execute, ResponseWrap.class);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (byte[] bytes : wrap.getData()) {
                byte[] decoded = codec.decodeFrame(Byte2StringUtil.hexStringToByteArray(Byte2StringUtil.byteArrayToHexString(bytes)));
                out.write(decoded);
            }
            byte[] bytes = out.toByteArray();
            System.out.println("获取到长度为：" + bytes.length);
            parse(bytes, "D:\\999.wav");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


}
