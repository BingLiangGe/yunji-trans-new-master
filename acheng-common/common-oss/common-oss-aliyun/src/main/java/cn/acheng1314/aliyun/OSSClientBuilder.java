package cn.acheng1314.aliyun;

import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import com.aliyun.oss.OSS;

public class OSSClientBuilder {
    /**
     * 连接参数
     */
    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    /**
     * bucket仓库名称枚举
     */
    private OSSBucketEnum bucketEnum;

    protected OSSClientBuilder() {
    }

    public OSSClientBuilder endpoint(String endpoint) {
        this.endpoint = endpoint;
        return this;
    }

    public OSSClientBuilder accessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
        return this;
    }

    public OSSClientBuilder accessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
        return this;
    }

    public OSSClientBuilder bucket(OSSBucketEnum bucketEnum) {
        this.bucketEnum = bucketEnum;
        return this;
    }

    public OSSClient build() {
        //创建阿里云OSS连接
        OSS ossClient = new com.aliyun.oss.OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        //判断Bucket是否存在，不存在会去创建一个Bucket
        OSSClient.createBucket(ossClient, bucketEnum);
        //返回当前操作对象
        return new OSSClient(ossClient, bucketEnum, endpoint);
    }
}