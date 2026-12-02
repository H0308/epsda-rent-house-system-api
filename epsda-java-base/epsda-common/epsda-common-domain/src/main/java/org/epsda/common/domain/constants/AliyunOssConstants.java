package org.epsda.common.domain.constants;

import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: 阿里云 OSS 模块常量定义
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 14:13
 * Package Name: org.epsda.common.domain.constants
 * Project Name: epsda-java-base
 */
public record AliyunOssConstants() {

    /**
     * 支持的图片文件扩展名集合（全小写）
     */
    public static final Set<String> SUPPORTED_IMAGE_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp");

    /**
     * 支持的图片 MIME 类型集合（全小写）
     */
    public static final Set<String> SUPPORTED_IMAGE_MIME =
            Set.of("image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp");

    /**
     * 默认的二进制流内容类型
     */
    public static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    /**
     * 原始文件名为空或非法时的默认文件名
     */
    public static final String DEFAULT_FILENAME = "file";

    /**
     * HTTP 协议前缀
     */
    public static final String HTTP_PREFIX = "http://";

    /**
     * HTTPS 协议前缀
     */
    public static final String HTTPS_PREFIX = "https://";
}
