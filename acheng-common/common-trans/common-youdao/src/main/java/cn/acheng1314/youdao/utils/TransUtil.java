//package cn.acheng1314.youdao.utils;
//
//import lombok.extern.slf4j.Slf4j;
//import org.apache.http.Header;
//import org.apache.http.HttpEntity;
//import org.apache.http.NameValuePair;
//import org.apache.http.client.entity.UrlEncodedFormEntity;
//import org.apache.http.client.methods.CloseableHttpResponse;
//import org.apache.http.client.methods.HttpPost;
//import org.apache.http.impl.client.CloseableHttpClient;
//import org.apache.http.impl.client.HttpClients;
//import org.apache.http.message.BasicNameValuePair;
//import org.apache.http.util.EntityUtils;
//
//import java.io.ByteArrayOutputStream;
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Map;
//
//@Slf4j
//public final class TransUtil {
//
//    public static byte[] requestForHttp(String url, Map<String, String> params) throws IOException {
//
//        /** 创建HttpClient */
//        CloseableHttpClient httpClient = HttpClients.createDefault();
//
//        /** httpPost */
//        HttpPost httpPost = new HttpPost(url);
//        List<NameValuePair> paramsList = new ArrayList<>();
//        Iterator<Map.Entry<String, String>> it = params.entrySet().iterator();
//        while (it.hasNext()) {
//            Map.Entry<String, String> en = it.next();
//            String key = en.getKey();
//            String value = en.getValue();
//            paramsList.add(new BasicNameValuePair(key, value));
//        }
//        httpPost.setEntity(new UrlEncodedFormEntity(paramsList, "UTF-8"));
//        CloseableHttpResponse httpResponse = httpClient.execute(httpPost);
//        try {
//            Header[] contentType = httpResponse.getHeaders("Content-Type");
//            if ("audio/mp3".equals(contentType[0].getValue())) {
//                //如果响应是wav
//                HttpEntity httpEntity = httpResponse.getEntity();
//                ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                httpResponse.getEntity().writeTo(baos);
//                byte[] result = baos.toByteArray();
//                EntityUtils.consume(httpEntity);
////	                if(result != null){//合成成功
////	                    String file = "d:/"+System.currentTimeMillis() + ".mp3";
////	                    byte2File(result,file);
////	                }
//                return result;
//            } else if ("audio/x-wav".equals(contentType[0].getValue())) {
//                //如果响应是wav
//                HttpEntity httpEntity = httpResponse.getEntity();
//                ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                httpResponse.getEntity().writeTo(baos);
//                byte[] result = baos.toByteArray();
//                EntityUtils.consume(httpEntity);
////	                if(result != null){//合成成功
////	                    String file = "d:/"+System.currentTimeMillis() + ".wav";
////	                    byte2File(result,file);
////	                }
//
//                return result;
//            } else {
//                /** 响应不是音频流，直接显示结果 */
//                HttpEntity httpEntity = httpResponse.getEntity();
//                String json = EntityUtils.toString(httpEntity, "UTF-8");
//                EntityUtils.consume(httpEntity);
//                log.info(json);
//            }
//        } finally {
//            try {
//                if (httpResponse != null) {
//                    httpResponse.close();
//                }
//            } catch (IOException e) {
//                log.info("## release resouce error ##" + e);
//            }
//        }
//
//        return null;
//    }
//
//    private static void byte2File(byte[] result, String file) {
//        File audioFile = new File(file);
//        FileOutputStream fos = null;
//        try {
//            fos = new FileOutputStream(audioFile);
//            fos.write(result);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            if (fos != null) {
//                try {
//                    fos.close();
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//
//    }
//
//
//}
