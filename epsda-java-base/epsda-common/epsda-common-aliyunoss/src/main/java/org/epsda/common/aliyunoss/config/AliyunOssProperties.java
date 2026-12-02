package org.epsda.common.aliyunoss.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Created with IntelliJ IDEA.
 * Description: 阿里云 OSS 公共模块配置属性
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 13:57
 * Package Name: org.epsda.common.aliyunoss.config
 * Project Name: epsda-java-base
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "epsda.aliyun-oss")
public class AliyunOssProperties {

    /**
     * 是否开启当前模块的阿里云 OSS 自动装配
     */
    private boolean enabled = true;

    /**
     * OSS 访问域名 Endpoint（如 {@code oss-cn-hangzhou.aliyuncs.com} 或含协议前缀的完整地址）
     */
    private String endpoint;

    /**
     * 阿里云访问密钥 AccessKey ID
     */
    private String accessKeyId;

    /**
     * 阿里云访问密钥 AccessKey Secret
     */
    private String accessKeySecret;

    /**
     * 目标存储空间 Bucket 名称
     */
    private String bucketName;

    /**
     * OSS 地域标识（可选，如 {@code cn-hangzhou}；配置后自动启用 V4 签名算法）
     */
    private String region;

    /**
     * 自定义文件访问域名或 CDN 加速域名（可选，未配置时默认拼接 {@code https://{bucketName}.{endpointHost}}）
     */
    private String customDomain;
}
