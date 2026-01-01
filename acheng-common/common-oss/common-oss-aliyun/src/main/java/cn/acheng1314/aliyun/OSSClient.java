package cn.acheng1314.aliyun;

import acheng1314.cn.constants.AliYunConstants;
import cn.acheng1314.aliyun.model.OSSUrlGetRequestParams;
import cn.acheng1314.aliyun.sts.StsRequest;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import cn.acheng1314.aliyun.sts.StsResponse;
import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CreateBucketRequest;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 请在执行完操作之后，使用shutDown()关闭该次实例的OSS流。
 * 如是获取URL 或者认证token等操作。则无需调用shutDown()
 *
 * @Title: OSSClient服务类
 * @Author: X-TAN
 * @Date: 2020/6/1 13:34
 */
public class OSSClient {
    /**
     * 阿里云的ossClient
     */
    private final OSS ossClient;

    /**
     * 仓库名称枚举
     */
    private final OSSBucketEnum bucketEnum;


    private final String endpoint;

    //私有化构造，防止外部实例生成
    protected OSSClient(OSS ossClient, OSSBucketEnum bucketEnum, String endpoint) {
        this.ossClient = ossClient;
        this.bucketEnum = bucketEnum;
        this.endpoint = endpoint;
    }

    /**
     * 动态设置连接配置参数
     *
     * @return
     */
    public static OSSClientBuilder Builder() {
        return new OSSClientBuilder();
    }

    /**
     * 获取同账号，不同地区的连接配置
     *
     * @param bucketEnum 仓库名称
     * @param endpoint   地区地址
     * @return
     */
    public static OSSClient Builder(OSSBucketEnum bucketEnum, String endpoint) {
        return Builder()
                .accessKeyId(AliYunConstants.accessKeyId)
                .accessKeySecret(AliYunConstants.secretAccessKey)
                .endpoint(endpoint)
                .bucket(bucketEnum)
                .build();
    }

//    /**
//     * 获取默认的连接配置
//     *
//     * @param bucketEnum 仓库名称
//     * @return
//     */
//    public static OSSClient Builder(OSSBucketEnum bucketEnum) {
//        return Builder()
//                .accessKeyId(AliYunConstants.accessKeyId)
//                .accessKeySecret(AliYunConstants.secretAccessKey)
//                .endpoint(AliYunConstants.ossEndpoint)
//                .bucket(bucketEnum)
//                .build();
//    }

    /**
     * 阿里上传OSS sts参数，提供给客户端直接使用
     *
     * @param stsConfig
     * @return
     */
    public static StsResponse ossToken(StsRequest stsConfig) {
        String policy = null;
        try {
            // 构造default profile（参数留空，无需添加region ID）
            IClientProfile profile = DefaultProfile.getProfile("", stsConfig.getOssSecurityKeyId(), stsConfig.getOssSecurityAccessSecret());
            // 用profile构造client
            DefaultAcsClient client = new DefaultAcsClient(profile);
            final AssumeRoleRequest request = new AssumeRoleRequest();
            request.setSysEndpoint(stsConfig.getOssSecurityUrl());
            request.setSysMethod(MethodType.POST);
            request.setRoleArn(stsConfig.getOssSecurityRoleArn());
            request.setRoleSessionName(stsConfig.getOssSecurityRoleSessionName());
            request.setDurationSeconds(15 * 60L);//最小15分钟
            request.setPolicy(policy); // Optional
            final AssumeRoleResponse response = client.getAcsResponse(request);
            StsResponse stsVO = new StsResponse();
            stsVO.setAccessKeyId(response.getCredentials().getAccessKeyId());
            stsVO.setAccessKeySecret(response.getCredentials().getAccessKeySecret());
            stsVO.setSecurityToken(response.getCredentials().getSecurityToken());
            stsVO.setExpiration(response.getCredentials().getExpiration());
            stsVO.setRequestId(response.getRequestId());
            client.shutdown();
            return stsVO;
        } catch (ClientException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        StsResponse stsResponse = OSSClient.ossToken(StsRequest.createDefault());
        System.out.println(stsResponse);
    }

    /**
     * 是否存在该文件
     *
     * @param key 储存在oss服务器的图片唯一标识
     * @return
     */
    public Boolean exist(String key) {
        return exist(key, false);
    }

    /**
     * 是否存在该文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    public Boolean exist(OSSYunJiSpeechFolderEnum folder, String key) {
        return exist(folder.getName() + key);
    }


    /**
     * 是否存在该文件
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    public Boolean exist(OSSYunJiSpeechFolderEnum folder, String key, boolean shutDown) {
        return exist(folder.getName() + key, shutDown);
    }

    /**
     * 是否存在该文件
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    public Boolean exist(String key, boolean shutDown) {
        try {
            return ossClient.doesObjectExist(bucketEnum.getName(), key);
        } finally {
            if (shutDown) shutDown();
        }
    }


    /**
     * 获取上传地址
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    public URL uploadUrl(OSSYunJiSpeechFolderEnum folder, String key) {
        return uploadUrl(folder, key, false);
    }

    /**
     * 获取上传地址
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    public URL uploadUrl(OSSYunJiSpeechFolderEnum folder, String key, boolean shutDown) {
        // 生成签名URL。
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketEnum.getName(), folder.getName() + key, HttpMethod.PUT);
        // 设置过期时间。
        Date expiration = new Date(System.currentTimeMillis() + 60L * 1000 * 5);
        request.setExpiration(expiration);
        // 设置Content-Type。
        request.setContentType("application/octet-stream");
        // 添加用户自定义元信息。
        request.addUserMetadata("author", "yunji");
        // 生成签名URL（HTTP PUT请求）。
        URL signedUrl = ossClient.generatePresignedUrl(request);
        if (shutDown) shutDown();
        return signedUrl;
    }

    /**
     * 上传文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @param data   需要上传的文件
     * @return
     */
    @SneakyThrows
    public OSSClient put(OSSYunJiSpeechFolderEnum folder, String key, InputStream data) {
        ossClient.putObject(bucketEnum.getName(), folder.getName() + key, data);
        data.close();
        return this;
    }

    /**
     * 上传带有格式的文件
     *
     * @param folder     储存在oss服务器的文件夹
     * @param key        储存在oss服务器的图片唯一标识
     * @param data       需要上传的文件
     * @param dataLength 需要上传的文件的长度
     * @param extension  扩展名
     * @return
     */
    @SneakyThrows
    public OSSClient put(OSSYunJiSpeechFolderEnum folder, String key, InputStream data, int dataLength, String extension) {
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentType(getExtensionType(extension));
        meta.setContentLength(dataLength);
        //开始上传
        ossClient.putObject(bucketEnum.getName(), folder.getName() + key, data, meta);
        data.close();
        return this;
    }

    /**
     * 获取文件流
     *
     * @param key 储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(String key) {
        return getInputStream(key, false);
    }

    /**
     * 获取文件流
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(OSSYunJiSpeechFolderEnum folder, String key) {
        return getInputStream(folder.getName() + key);
    }

    /**
     * 获取文件流
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(OSSYunJiSpeechFolderEnum folder, String key, boolean shutDown) {
        return getInputStream(folder.getName() + key, shutDown);
    }

    /**
     * 获取文件流
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(String key, boolean shutDown) {
        try {
            return ossClient.getObject(bucketEnum.getName(), key).getObjectContent();
        } finally {
            if (shutDown) shutDown();
        }
    }


    /**
     * 获取文件流
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(OSSYunJiSpeechFolderEnum folder, String key) {
        return getByteArray(folder.getName() + key, false);
    }

    /**
     * 获取文件流
     *
     * @param key 储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(String key) {
        return getByteArray(key, false);
    }

    /**
     * 获取文件流
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(OSSYunJiSpeechFolderEnum folder, String key, boolean shutDown) {
        return getByteArray(folder.getName() + key, shutDown);
    }

    /**
     * 获取文件流
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @param shutDown 是否执行完该方法后退出该OSS服务
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(String key, boolean shutDown) {
        try (InputStream objectContent = ossClient.getObject(bucketEnum.getName(), key).getObjectContent()) {
            return IOUtils.toByteArray(objectContent);
        } finally {
            if (shutDown) shutDown();
        }
    }

    /**
     * 删除文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    public OSSClient delete(OSSYunJiSpeechFolderEnum folder, String key) {
        delete(folder.getName() + key);
        return this;
    }

    /**
     * 删除文件
     *
     * @param key 储存在oss服务器的图片唯一标识
     * @return
     */
    public OSSClient delete(String key) {
        ossClient.deleteObject(bucketEnum.getName(), key);
        return this;
    }

    /**
     * 获取带时效的文件地址
     *
     * @return
     */
    public String url(OSSUrlGetRequestParams request) {

        //如果存在文件夹概念，使用文件夹+key的方式进行url获取
        String key = request.getKey();

        if (request.getFolder() != null) key = request.getFolder().getName() + key;

        try {
            if (null == request.getTime() || 0 == request.getTime()) {
                return String.format("http://%s.%s/%s", bucketEnum.getName(), endpoint.substring(7), key);
            }
            // 设置URL过期时间为(time)分钟
            Date expiration = new Date(System.currentTimeMillis() + 1000L * 60 * request.getTime());

            // 生成URL
            URL resultUrl = ossClient.generatePresignedUrl(bucketEnum.getName(), key, expiration, HttpMethod.GET);

            return null == resultUrl ? null : resultUrl.toString();
        } finally {
            if (Boolean.TRUE.equals(request.getShutDown())) shutDown();
        }
    }

    /**
     * 使用完需要释放资源
     */
    public void shutDown() {
        ossClient.shutdown();
    }

    /**
     * 创建ossBucket仓库
     *
     * @param ossClient
     * @param bucketEnum
     * @return
     */
    protected static void createBucket(OSS ossClient, OSSBucketEnum bucketEnum) {
        //如果该Bucket已经存在，直接返回
        if (ossClient.doesBucketExist(bucketEnum.getName())) {
            return;
        }
        // 创建CreateBucketRequest对象。
        CreateBucketRequest createBucketRequest = new CreateBucketRequest(bucketEnum.getName());
        // 如果创建存储空间的同时需要指定存储类型以及数据容灾类型, 可以参考以下代码。
        // 此处以设置存储空间的存储类型为标准存储为例。
        // createBucketRequest.setStorageClass(StorageClass.Standard);
        // 默认情况下，数据容灾类型为本地冗余存储，即DataRedundancyType.LRS。如果需要设置数据容灾类型为同城冗余存储，请替换为DataRedundancyType.ZRS。
        // createBucketRequest.setDataRedundancyType(DataRedundancyType.ZRS)
        // 创建存储空间。
        ossClient.createBucket(createBucketRequest);
    }

    /**
     * 文件扩展名类型
     *
     * @param extension
     * @return
     */
    private static String getExtensionType(String extension) {
        switch (extension.toLowerCase()) {
            case ".bmp":
                return "image/bmp";
            case ".gif":
                return "image/gif";
            case ".jpeg":
                return "image/jpeg";
            case ".jpg":
                return "image/jpeg";
            case (".png"):
                return "image/jpeg";
            case ".html":
                return "text/html";
            case ".txt":
                return "text/plain";
            case ".xml":
                return "text/xml";
            case ".vsd":
                return "application/vnd.visio";
            case "stream":
                return "application/octet-stream";
            default:
                return ".txt";
        }
    }
}
