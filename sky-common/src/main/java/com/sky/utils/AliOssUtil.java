package com.sky.utils;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import java.io.ByteArrayInputStream;

@Data
@AllArgsConstructor
@Slf4j
public class AliOssUtil {

    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;

    /**
     * 文件上传
     *
     * @param bytes
     * @param objectName
     * @return
     */
    public String upload(byte[] bytes, String objectName) {

        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 创建PutObject请求。
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(bytes));
        } catch (OSSException oe) {
            log.error("OSS拒绝上传文件，objectName={}", objectName, oe);
            throw new IllegalStateException("原图上传失败", oe);
        } catch (ClientException ce) {
            log.error("OSS上传连接失败，objectName={}", objectName, ce);
            throw new IllegalStateException("原图上传失败", ce);
        }
        finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }

        //文件访问路径规则 https://BucketName.Endpoint/ObjectName
        StringBuilder stringBuilder = new StringBuilder("https://");
        stringBuilder
                .append(bucketName)
                .append(".")
                .append(endpoint)
                .append("/")
                .append(objectName);

        log.info("文件上传到:{}", stringBuilder.toString());

        return stringBuilder.toString();
    }
//    构建一个缩略图的返回地址供前端分页查询的时候使用，以免图片过多会下载原图
    public  String thumbnailUrl(String imageUrl, int width, int height){
//        构建请求的地址
        String prefix = "https://" + bucketName + "." + endpoint + "/";
        // 空地址、其他来源的图片、已有参数的地址，保持原样
        if (imageUrl == null
                || !imageUrl.startsWith(prefix)
                || imageUrl.length() == prefix.length()
                || imageUrl.contains("?")
                || imageUrl.contains("#")) {
            return imageUrl;
        }

        return imageUrl + "?x-oss-process=image/resize,m_lfit,w_"
        + width + ",h_" + height + ",limit_1";
    }
}
