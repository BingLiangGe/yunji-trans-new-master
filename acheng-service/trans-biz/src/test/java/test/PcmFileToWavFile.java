package test;

import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import lombok.SneakyThrows;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 22:04
 * @Version: 1.0
 */
public class PcmFileToWavFile {

    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/2021-03-17_12_41_47.pcm");
        FileUtil.bytes2File(Pcm2Wav.parse(bytes, 16000), "/Users/x-tan/Desktop/ko.wav");


//        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/你好.wav");
//        FileUtil.bytes2File(Pcm2Wav.wavToPcm(bytes), "/Users/x-tan/Desktop/20200715092916.pcm");
    }
}
