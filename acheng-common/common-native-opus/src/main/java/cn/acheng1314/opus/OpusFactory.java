package cn.acheng1314.opus;

import lombok.Builder;
import lombok.Getter;

/**
 * opus工厂，负责生成opus相关的基础信息
 */
@Builder
@Getter
public class OpusFactory {

    /**
     * opus编码的采样率和frame绑定枚举
     */
    enum OpusCodecModelType {
        /**
         * opus各种采样率以及推荐的frame大小绑定
         */
        RATE_8000(8000, 160),
        RATE_12000(12000, 240),
        RATE_16000(16000, 160),
        RATE_24000(24000, 240),
        RATE_48000(48000, 120);

        @Getter
        private final int rate;
        @Getter
        private final int frameSize;

        OpusCodecModelType(int rate, int frameSize) {
            this.rate = rate;
            this.frameSize = frameSize;
        }

        /**
         * 根据标准格式获取分片大小，在short类型的opus编码解码中需要使用到
         *
         * @param channel
         * @return
         */
        public int getChunkSize(int channel) {
            return this.frameSize * channel * 2;
        }

//        public int getFrameSize(int channel) {
//            return getChunkSize(channel);
//        }

        @Override
        public String toString() {
            return "OpusCodecModelType{" +
                    "rate=" + rate +
                    ", frameSize=" + frameSize +
                    '}';
        }
    }

    /**
     * Opus的声音通道
     */
    enum OpusChannel {
        /**
         * 单声道
         */
        mono(1),
        /**
         * 双声道
         */
        stereo(2);

        @Getter
        private final int channel;

        OpusChannel(int channel) {
            this.channel = channel;
        }

        @Override
        public String toString() {
            return "OpusChannel{" +
                    "channel=" + channel +
                    '}';
        }
    }

    enum OpusAudioType {
        /**
         * opus音频相关的配置，默认使用 audio 类型
         */
        voip(2048),
        audio(2049),
        lowdelay(2051);

        @Getter
        private final int code;

        OpusAudioType(int code) {
            this.code = code;
        }
    }

    private OpusCodecModelType codecModelType;
    private OpusChannel channel;
    private OpusAudioType audioType;

    /**
     * 获取默认配置
     *
     * @return
     */
    public static OpusFactory getDefault() {
        return OpusFactory.builder()
                .codecModelType(OpusCodecModelType.RATE_16000)
                .channel(OpusChannel.mono)
                .audioType(OpusAudioType.audio)
                .build();
    }

}
