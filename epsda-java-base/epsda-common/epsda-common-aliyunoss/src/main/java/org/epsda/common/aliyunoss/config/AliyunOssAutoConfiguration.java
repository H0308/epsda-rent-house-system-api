package org.epsda.common.aliyunoss.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import org.epsda.common.aliyunoss.utils.OssFileUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: 阿里云 OSS 公共模块自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 13:57
 * Package Name: org.epsda.common.aliyunoss.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration
@ConditionalOnClass(OSS.class)
@ConditionalOnProperty(prefix = "epsda.aliyun-oss", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(AliyunOssProperties.class)
public class AliyunOssAutoConfiguration {

    /**
     * 注册阿里云 {@link OSS} 客户端 Bean，并在容器销毁时自动调用 {@link OSS#shutdown()} 释放连接池资源
     *
     * @param properties 阿里云 OSS 配置属性
     * @return {@link OSS} 客户端实例
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean(OSS.class)
    @ConditionalOnProperty(prefix = "epsda.aliyun-oss", name = "endpoint")
    public OSS aliyunOssClient(AliyunOssProperties properties) {
        Assert.hasText(properties.getEndpoint(), "epsda.aliyun-oss.endpoint must not be blank");
        Assert.hasText(properties.getAccessKeyId(), "epsda.aliyun-oss.access-key-id must not be blank");
        Assert.hasText(properties.getAccessKeySecret(), "epsda.aliyun-oss.access-key-secret must not be blank");
        Assert.hasText(properties.getBucketName(), "epsda.aliyun-oss.bucket-name must not be blank");

        DefaultCredentialProvider credentialsProvider = new DefaultCredentialProvider(
                properties.getAccessKeyId().trim(),
                properties.getAccessKeySecret().trim()
        );

        OSSClientBuilder.OSSClientBuilderImpl builder = OSSClientBuilder.create()
                .endpoint(properties.getEndpoint().trim())
                .credentialsProvider(credentialsProvider);

        if (StringUtils.hasText(properties.getRegion())) {
            ClientBuilderConfiguration clientConfiguration = new ClientBuilderConfiguration();
            clientConfiguration.setSignatureVersion(SignVersion.V4);
            builder.clientConfiguration(clientConfiguration)
                    .region(properties.getRegion().trim());
        }

        return builder.build();
    }

    /**
     * 注册阿里云 OSS 文件操作工具类 Bean
     *
     * @param ossClient  阿里云 OSS 客户端
     * @param properties 阿里云 OSS 配置属性
     * @return {@link OssFileUtil} 实例
     */
    @Bean
    @ConditionalOnBean(OSS.class)
    @ConditionalOnMissingBean(OssFileUtil.class)
    public OssFileUtil ossFileUtil(OSS ossClient, AliyunOssProperties properties) {
        return new OssFileUtil(ossClient, properties);
    }
}
