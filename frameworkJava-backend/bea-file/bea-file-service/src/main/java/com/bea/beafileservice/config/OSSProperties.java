package com.bea.beafileservice.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云 OSS 配置信息，从 nacos 读取
 *
 * @author bea
 */
@Slf4j
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "oss")
@ConditionalOnProperty(value = "storage.type", havingValue = "oss")
public class OSSProperties {

    /**
     * oss 是否内网上传
     */
    private Boolean internal;

    /**
     * oss 的 endpoint
     */
    private String endpoint;

    /**
     * oss 的 endpoint 的内部地址
     */
    private String intEndpoint;

    /**
     * 地域的代码
     */
    private String region;

    /**
     * ak
     */
    private String accessKeyId;

    /**
     * sk
     */
    private String accessKeySecret;

    /**
     * 存储桶
     */
    private String bucketName;

    /**
     * 路径前缀，加在 endPoint 之后
     */
    private String pathPrefix;

    /**
     * 获取访问 URL
     *
     * @return url 信息
     */
    public String getBaseUrl() {
        return "https://" + bucketName + "." + endpoint + "/";
    }

    /**
     * 获取内部访问 URL
     *
     * @return 内部访问 URL
     */
    public String getInternalBaseUrl() {
        return "http://" + bucketName + "." + intEndpoint + "/";
    }
}
