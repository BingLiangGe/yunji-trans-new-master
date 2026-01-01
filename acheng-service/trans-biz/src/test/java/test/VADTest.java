package test;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.AudioUtil;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.Pcm2Wav;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.vad.VadUtil;
import cn.acheng1314.vad.model.SlicesModel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.SneakyThrows;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 22:04
 * @Version: 1.0
 */
public class VADTest {

//    @SneakyThrows
//    public static void main(String[] args) {
////        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/ko.pcm");
////        FileUtil.bytes2File(Pcm2Wav.parse(bytes, 16000), "/Users/x-tan/Desktop/ko.wav");
//
//
//        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/你好.wav");
//        FileUtil.bytes2File(Pcm2Wav.wavToPcm(bytes), "/Users/x-tan/Desktop/20200715092916.pcm");
//    }

    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/wave_file_doubles.txt");
        String s = new String(bytes);
        JSONObject jsonObject = JSON.parseObject(s);
        JSONArray data = jsonObject.getJSONArray("data");
        List<byte[]> collect = data.stream().map(item -> Byte2StringUtil.hexStringToByteArray(item.toString())).collect(Collectors.toList());
//        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//        BigDecimal total = BigDecimal.ZERO;
//        for (int i = 0; i < collect.size(); i++) {
//            byte[] pcm = collect.get(i);
//            byte[] parse = Pcm2Wav.parse(collect.get(i), 16000);
//            FileUtil.bytes2File(parse, String.format("/Users/x-tan/Desktop/%s.wav", i));
//            total = total.add(BigDecimal.valueOf(AudioUtil.audioTime(parse))).setScale(2, BigDecimal.ROUND_HALF_UP);
//            outputStream.write(pcm);
//            System.out.println(total + "s");
//        }
//        byte[] wav = Pcm2Wav.parse(outputStream.toByteArray(), 16000);
//        System.out.println(AudioUtil.audioTime(wav) + " s");//
//        FileUtil.bytes2File(wav, "/Users/x-tan/Desktop/all.wav");
        List<SlicesModel> slicesModels = VadUtil.slicesResolve(collect, AudioFormatEnum.WAV);
        System.out.println(JSON.toJSONString(slicesModels, SerializerFeature.PrettyFormat));


    }
}
