package cn.acheng1314.vad;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.AudioUtil;
import acheng1314.cn.util.Pcm2Wav;
import cn.acheng1314.vad.callback.VadAndResolveCallBack;
import cn.acheng1314.vad.callback.VadCallBack;
import cn.acheng1314.vad.model.SlicesModel;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class VadUtil {

    /**
     * 同步返回检测结果的切片音频集合
     *
     * @param bytes 源音频流
     * @return
     * @throws IOException
     */
    public static List<byte[]> vadAndSlices(byte[] bytes) throws IOException {
//        long startTime = System.currentTimeMillis();
//        double[] audioData = AudioUtil.byteArrayToDoubleArray(bytes);
//        List<byte[]> list = new ArrayList<>();
//        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        WebRTCVad vad = new WebRTCVad(16000, 1);
//        int binSize = 480;
//        double[] audioSample = new double[binSize];
//        int binIdx = 0;
//        for (int i = 0; i < audioData.length; i++) {
//            double currentSample = audioData[i];
//            binIdx = i % binSize;
//            //桶已装满，检查这个桶中是否有说话
//            if (binIdx == 0 && i > 0) {
//                if (vad.isSpeech(audioSample)) {
//                    byte[] outBytes = new byte[binSize * 2];
//                    in.read(outBytes, binIdx, outBytes.length);
//                    out.write(outBytes);
//                } else {
//                    if (out.size() != 0) list.add(out.toByteArray());
//                    out.reset();
//                }
//            }
//            audioSample[binIdx] = currentSample;
//        }
//        in.close();
//        out.close();
//        log.info("---------------检测结束,耗时:{}ms----------------", System.currentTimeMillis() - startTime);
//        return list;
        return Lists.newArrayList();
    }

    /**
     * 提供callback异步回调返回检测结果的切片音频
     *
     * @param bytes    源音频流
     * @param callBack 回调事件
     * @throws IOException
     */
    public static void vadAndSlices(byte[] bytes, VadCallBack callBack) throws IOException {
//        long startTime = System.currentTimeMillis();
//        double[] audioData = AudioUtil.byteArrayToDoubleArray(bytes);
//        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        WebRTCVad vad = new WebRTCVad(16000, 1);
//        int binSize = 480;
//        double[] audioSample = new double[binSize];
//        int binIdx = 0;
//        for (int i = 0; i < audioData.length; i++) {
//            double currentSample = audioData[i];
//            binIdx = i % binSize;
//            //桶已装满，检查这个桶中是否有说话
//            if (binIdx == 0 && i > 0) {
//                if (vad.isSpeech(audioSample)) {
//                    byte[] outBytes = new byte[binSize * 2];
//                    in.read(outBytes, binIdx, outBytes.length);
//                    out.write(outBytes);
//                } else {
//                    if (out.size() != 0) new Thread(() -> callBack.isSilence(out.toByteArray())).start();
//                    out.reset();
//                }
//            }
//            audioSample[binIdx] = currentSample;
//        }
//        in.close();
//        out.close();
//        log.info("---------------检测结束,耗时:{}ms----------------", System.currentTimeMillis() - startTime);
    }

    /**
     * 仅支持 16Bit PCM ,WAV音频
     * 同步返回检测结果的切片音频并返回解析结果集合
     *
     * @param bytes 源音频流
     * @return
     */
    public static List<SlicesModel> vadAndSlicesResolve(byte[] bytes) throws Exception {
        List<byte[]> slices = VadUtil.vadAndSlices(bytes);
        List<byte[]> slicesItemToWavList = new ArrayList<>();
        for (byte[] item : slices) {
            byte[] parse = Pcm2Wav.parse(item, AudioRateEnum.RATE_16000.getRate());
            slicesItemToWavList.add(parse);
        }
        slices.clear();
        return slicesResolve(slicesItemToWavList, AudioFormatEnum.WAV);
    }

    /**
     * 仅支持 16Bit PCM ,WAV音频
     * 提供callback异步回调，返回检测的切片音频并解析的结果
     *
     * @param bytes    源音频流
     * @param callBack 回调事件
     * @return
     */
    public static void vadAndSlicesResolve(byte[] bytes, VadAndResolveCallBack callBack) throws Exception {
//        log.info("开始静音切片, 文件大小:{}", bytes.length);
//        long startTime = System.currentTimeMillis();
//        double[] audioData = AudioUtil.byteArrayToDoubleArray(bytes);
//        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        WebRTCVad vad = new WebRTCVad(16000, 1);
//        int binSize = 160;
//        double[] audioSample = new double[binSize];
//        int binIdx = 0;
//        // 切片音频开始时间
//        BigDecimal start;
//        // 切片音频结束时间
//        BigDecimal end = BigDecimal.ZERO;
//        for (int i = 0; i < audioData.length; i++) {
//            double currentSample = audioData[i];
//            binIdx = i % binSize;
//            //桶已装满，检查这个桶中是否有说话
//            if (binIdx == 0 && i > 0) {
//                if (vad.isSpeech(audioSample)) {
//                    byte[] outBytes = new byte[binSize * 2];
//                    in.read(outBytes, binIdx, outBytes.length);
//                    out.write(outBytes);
//                } else {
//                    if (out.size() != 0) {
//                        byte[] result = out.toByteArray();
//                        //切片时长
//                        double slicesDuration = AudioUtil.audioTime(result);
//                        //切片音频开始时间戳
//                        start = end;
//                        //切片音频结束时间戳
//                        end = end.add(BigDecimal.valueOf(slicesDuration)).setScale(2, BigDecimal.ROUND_HALF_UP);
//                        BigDecimal finalStart = start;
//                        BigDecimal finalEnd = end;
//                        log.info("一句话切片完成，文件大小:{}", result.length);
//                        callBack.isSilence(SlicesModel.Builder(AudioFormatEnum.PCM, result, slicesDuration, finalStart.doubleValue(), finalEnd.doubleValue()));
//                    }
//                    out.reset();
//                }
//            }
//            audioSample[binIdx] = currentSample;
//        }
//        in.close();
//        out.close();
//        log.info("---------------检测结束,耗时:{}ms----------------", System.currentTimeMillis() - startTime);
    }


    /**
     * 切片音频集合解析
     *
     * @param slices 切片音频文件列表(每一个文件流都必须是标准的音频格式)
     * @param format 每个文件流的音频格式
     * @return
     */
    public static List<SlicesModel> slicesResolve(List<byte[]> slices, AudioFormatEnum format){
        //创建最终的结果集接收器
        List<SlicesModel> resultList = new ArrayList<>();
        // 切片音频开始时间
        BigDecimal start;
        // 切片音频结束时间
        BigDecimal end = BigDecimal.ZERO;
        for (int i = 0; i < slices.size(); i++) {
            byte[] result = slices.get(i);
            //切片时长
            double slicesDuration = AudioUtil.audioTime(result);
            //切片音频开始时间戳
            start = end;
            //切片音频结束时间戳
            end = end.add(BigDecimal.valueOf(slicesDuration)).setScale(2, BigDecimal.ROUND_HALF_UP);
            resultList.add(SlicesModel.Builder(format, result, slicesDuration, start.doubleValue(), end.doubleValue()));
        }
        return resultList;
    }
}
