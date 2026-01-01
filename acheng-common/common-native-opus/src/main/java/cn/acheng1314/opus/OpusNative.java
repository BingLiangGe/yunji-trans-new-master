package cn.acheng1314.opus;

/**
 * opus操作的nativ接口封装
 */
public class OpusNative {

    public void initParam(OpusFactory opusFactory) {
        initParam(
                opusFactory.getCodecModelType().getRate(),
                opusFactory.getChannel().getChannel(),
                opusFactory.getAudioType().getCode()
        );
    }

    private native void initParam(int rate, int channel, int audioType);

    public native int encoderInit(String seq);

    public native byte[] encode(String seq, byte[] bytes, int frameSize);

    /**
     * 释放编码器
     */
    public native void encoderRelease(String seq);

    public native int decoderInit(String seq);

    /**
     * 解码，把opus数据解码为pcm数据
     *
     * @param bytes     opus的字节码
     * @param frameSize opus的音频扇区数
     * @return
     */
    public native byte[] decode(String seq, byte[] bytes, int frameSize);

    /**
     * 释放opus的解码器
     */
    public native void decoderRelease(String seq);

    public native void release();

}
