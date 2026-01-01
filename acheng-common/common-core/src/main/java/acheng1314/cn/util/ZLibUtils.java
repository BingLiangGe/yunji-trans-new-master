package acheng1314.cn.util;

import acheng1314.cn.util.okhttp.utils.FileUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

//ZLib压缩工具
@Slf4j
public class ZLibUtils {

    //压缩直接数组 
    public static byte[] compress(byte[] data) {
        byte[] output = new byte[0];

        Deflater compresser = new Deflater();

        compresser.reset();
        compresser.setInput(data);
        compresser.finish();
        ByteArrayOutputStream bos = new ByteArrayOutputStream(data.length);
        try {
            byte[] buf = new byte[1024];
            while (!compresser.finished()) {
                int i = compresser.deflate(buf);
                bos.write(buf, 0, i);
            }
            output = bos.toByteArray();
        } catch (Exception e) {
            output = data;
            e.printStackTrace();
        } finally {
            try {
                bos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        compresser.end();
        return output;
    }

    //压缩 字节数组到输出流
    public static void compress(byte[] data, OutputStream os) {
        DeflaterOutputStream dos = new DeflaterOutputStream(os);

        try {
            dos.write(data, 0, data.length);

            dos.finish();

            dos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //解压缩 字节数组
    public static byte[] decompress(byte[] data) {
        byte[] output = new byte[0];

        Inflater decompresser = new Inflater();
        decompresser.reset();
        decompresser.setInput(data);

        ByteArrayOutputStream o = new ByteArrayOutputStream(data.length);
        try {
            byte[] buf = new byte[1024];
            while (!decompresser.finished()) {
                int i = decompresser.inflate(buf);
                o.write(buf, 0, i);
            }
            output = o.toByteArray();
        } catch (Exception e) {
            output = data;
            e.printStackTrace();
        } finally {
            try {
                o.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        decompresser.end();
        return output;
    }

    //解压缩 输入流 到字节数组
    public static byte[] decompress(InputStream is) {
        InflaterInputStream iis = new InflaterInputStream(is);
        ByteArrayOutputStream o = new ByteArrayOutputStream(1024);
        try {
            int i = 1024;
            byte[] buf = new byte[i];

            while ((i = iis.read(buf, 0, i)) > 0) {
                o.write(buf, 0, i);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return o.toByteArray();
    }


    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtil.file2byte("D:\\123.pcm");

        List<String> result = new ArrayList<>();

        InputStream input = new ByteArrayInputStream(bytes);

        int len = 0;
        byte[] readData = new byte[2048];
        while ((len = input.read(readData)) != -1) {
            result.add(Byte2StringUtil.byteArrayToHexString(readData));
        }
        log.info("文件原长度为：{}", bytes.length);
        AtomicInteger size = new AtomicInteger();

        result.forEach(str ->{
            size.addAndGet(str.length());
        });
        log.info("转换16进制长度为：{}", size.get());

        byte[] compress = compress(bytes);
        log.info("压缩后长度为：{}", compress.length);

        byte[] decompress = decompress(compress);
        log.info("还原后长度为：{}", decompress.length);

        String oldStr = Byte2StringUtil.byteArrayToHexString(bytes);
        String newStr = Byte2StringUtil.byteArrayToHexString(decompress);

        log.info("压缩前和压缩还原后比较结果：{}", StringUtils.compare(oldStr, newStr));
    }
}  
