package com.jemmy.framework.component.ali.oss;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.jemmy.config.AliOssConfig;

import java.io.File;
import java.io.InputStream;
import java.util.Date;

public class AliOssController {

    // 创建OSSClient实例。
    public static OSS getOssClient() {
        return new OSSClientBuilder().build(AliOssConfig.endpoint, AliOssConfig.accessKeyId, AliOssConfig.accessKeySecret);
    }

    public static void uploadFile(InputStream inputStream, String name) {
        // 创建OSSClient实例。
        OSS ossClient = getOssClient();
        // 上传文件流
        ossClient.putObject(AliOssConfig.bucketName, name, inputStream);
        // 关闭OSSClient。
        ossClient.shutdown();
    }

    public static void uploadFile(File file, String name) {
        // 创建OSSClient实例。
        OSS ossClient = getOssClient();
        // 上传文件流
        ossClient.putObject(AliOssConfig.bucketName, name, file);
        // 关闭OSSClient。
        ossClient.shutdown();
    }

    public static String uploadFile(File file, String path, String name, Date expiration) {
        // 创建OSSClient实例。
        OSS ossClient = getOssClient();
        // 添加临时文件前缀
        name = "temporary-" + name;
        ObjectMetadata objectMetadata = new ObjectMetadata();
        // 设置过期时间
        objectMetadata.setExpirationTime(expiration);
        // 设置为私有
        objectMetadata.setObjectAcl(CannedAccessControlList.Private);
        // 上传文件流
        ossClient.putObject(AliOssConfig.bucketName, path + name, file, objectMetadata);
        String url = ossClient.generatePresignedUrl(AliOssConfig.bucketName, path + name, expiration).toString();
        // 关闭OSSClient。
        ossClient.shutdown();
        return url;
    }
}
