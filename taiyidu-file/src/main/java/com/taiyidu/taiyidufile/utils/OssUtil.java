package com.taiyidu.taiyidufile.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

@Component
public class OssUtil {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        // OSSClient 线程安全，全局复用一个实例即可
        this.ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }

    /**
     * 流式上传
     *
     * @param objectName  OSS 对象名（如 book/2026/12/02/xxx.pdf）
     * @param inputStream 文件流（调用方负责关闭）
     * @param size        文件大小，可为 null（null 时 OSS 会走 chunked 传输）
     * @param contentType MIME 类型，可为 null
     */
    public void upload(String objectName, InputStream inputStream, Long size, String contentType) {
        ObjectMetadata metadata = new ObjectMetadata();
        if (size != null) {
            metadata.setContentLength(size);
        }
        if (contentType != null) {
            metadata.setContentType(contentType);
        }
        PutObjectRequest request = new PutObjectRequest(bucketName, objectName, inputStream, metadata);
        ossClient.putObject(request);
    }

    /**
     * 上传并指定 Content-Disposition（让浏览器下载而非预览）
     */
    public void uploadAsAttachment(String objectName, InputStream inputStream,
                                   Long size, String contentType, String fileName) {
        ObjectMetadata metadata = new ObjectMetadata();
        if (size != null) {
            metadata.setContentLength(size);
        }
        if (contentType != null) {
            metadata.setContentType(contentType);
        }
        metadata.setContentDisposition("attachment; filename=\"" + fileName + "\"");
        ossClient.putObject(new PutObjectRequest(bucketName, objectName, inputStream, metadata));
    }

    /**
     * 下载（返回 OSSObject，调用方需关闭其 content）
     */
    public OSSObject download(String objectName) {
        return ossClient.getObject(bucketName, objectName);
    }

    /**
     * 判断对象是否存在
     */
    public boolean exists(String objectName) {
        return ossClient.doesObjectExist(bucketName, objectName);
    }

    /**
     * 删除对象
     */
    public void delete(String objectName) {
        ossClient.deleteObject(bucketName, objectName);
    }

    /**
     * 生成预签名 URL（私有 Bucket 访问用）
     *
     * @param expireSeconds 有效期（秒）
     */
    public String generatePresignedUrl(String objectName, long expireSeconds) {
        Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000);
        URL url = ossClient.generatePresignedUrl(bucketName, objectName, expiration);
        return url.toString();
    }

    /**
     * 公共读 Bucket 的直接访问 URL
     */
    public String buildPublicUrl(String objectName) {
        return "https://" + bucketName + "." + endpoint.replace("https://", "").replace("http://", "")
                + "/" + objectName;
    }

    public String getBucketName() {
        return bucketName;
    }
}