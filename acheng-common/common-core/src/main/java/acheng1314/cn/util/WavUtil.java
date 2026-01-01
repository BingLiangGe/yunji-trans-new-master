package acheng1314.cn.util;

/**
 * 生成WAV文件头工具
 */
public final class WavUtil {

    /**
     * pcm转wav
     *
     * @param data
     * @return
     */
    public static byte[] buildWav(byte[] data, int sampleRate) {
        int totalWavSize = data.length + 36;
        int channels = 1;
        int ENCODING_FORMAT = 16;
        int byteRate = sampleRate * channels * ENCODING_FORMAT / 8;
        int totalPcmSize = data.length;
        byte[] header = new byte[44];
        header[0] = 'R'; // RIFF
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = (byte) (totalWavSize & 0xff);//数据大小
        header[5] = (byte) ((totalWavSize >> 8) & 0xff);
        header[6] = (byte) ((totalWavSize >> 16) & 0xff);
        header[7] = (byte) ((totalWavSize >> 24) & 0xff);
        header[8] = 'W';//WAVE
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        //FMT Chunk
        header[12] = 'f'; // 'fmt '
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';//过渡字节
        //数据大小
        header[16] = 16; // 4 bytes: size of 'fmt ' chunk
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        //编码方式 10H为PCM编码格式
        header[20] = 1; // format = 1
        header[21] = 0;
        //通道数
        header[22] = (byte) channels;
        header[23] = 0;
        //采样率，每个通道的播放速度
        header[24] = (byte) (sampleRate & 0xff);
        header[25] = (byte) ((sampleRate >> 8) & 0xff);
        header[26] = (byte) ((sampleRate >> 16) & 0xff);
        header[27] = (byte) ((sampleRate >> 24) & 0xff);
        //音频数据传送速率,采样率*通道数*采样深度/8
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        // 确定系统一次要处理多少个这样字节的数据，确定缓冲区，通道数*采样位数
        header[32] = (byte) (channels * 16 / 8);
        header[33] = 0;
        //每个样本的数据位数
        header[34] = 16;
        header[35] = 0;
        //Data chunk
        header[36] = 'd';//data
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = (byte) (totalPcmSize & 0xff);
        header[41] = (byte) ((totalPcmSize >> 8) & 0xff);
        header[42] = (byte) ((totalPcmSize >> 16) & 0xff);
        header[43] = (byte) ((totalPcmSize >> 24) & 0xff);

        byte[] result = new byte[data.length + header.length];
        System.arraycopy(header, 0, result, 0, header.length);
        System.arraycopy(data, 0, result, header.length, data.length);
        return result;
    }

    /**
     * 生成wav的头
     * @return
     */
    public static byte[] buildWavHeader() {
        long pcmLength = 44;
        long dataLength = 44;
        int sampleRate = 16000;
        int channels = 16;
        int byteRate = 8000;
        //wave文件头44个字节
        byte[] header = new byte[44];
        /*0-11字节(RIFF chunk ：riff文件描述块)*/
        header[0] = 'R';
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = (byte) (dataLength * 0xff); //取一个字节（低8位）
        header[5] = (byte) ((dataLength >> 8) * 0xff); //取一个字节 （中8位）
        header[6] = (byte) ((dataLength >> 16) * 0xff); //取一个字节 (次8位)
        header[7] = (byte) ((dataLength >> 24) * 0xff); //取一个字节 （高8位）
        header[8] = 'W';
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        /*13-35字节(fmt chunk : 数据格式信息块)*/
        header[12] = 'f';
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' '; //要有一个空格
        header[16] = 16;
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        header[20] = 1;
        header[21] = 0;
        header[22] = (byte) channels;
        header[23] = 0;
        header[24] = (byte) (sampleRate * 0xff);
        header[25] = (byte) ((sampleRate >> 8) * 0xff);
        header[26] = (byte) ((sampleRate >> 16) * 0xff);
        header[27] = (byte) ((sampleRate >> 24) * 0xff);
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        header[32] = (16 * 2 / 8); //
        header[33] = 0;
        header[34] = 16;
        header[35] = 0;
        /*36字节之后 (data chunk : 数据块)*/
        header[36] = 'd';
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = (byte) (pcmLength & 0xff);
        header[41] = (byte) ((pcmLength >> 8) & 0xff);
        header[42] = (byte) ((pcmLength >> 16) & 0xff);
        header[43] = (byte) ((pcmLength >> 24) & 0xff);
        //写入文件头
        return header;
    }
}
