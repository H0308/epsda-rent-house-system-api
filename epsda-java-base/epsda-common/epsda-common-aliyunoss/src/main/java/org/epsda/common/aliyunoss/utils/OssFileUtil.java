package org.epsda.common.aliyunoss.utils;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import org.epsda.common.aliyunoss.config.AliyunOssProperties;
import org.epsda.common.aliyunoss.model.OssFileObject;
import org.epsda.common.bizexception.exception.OssException;
import org.epsda.common.domain.constants.AliyunOssConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: 阿里云 OSS 文件上传与下载工具类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 14:17
 * Package Name: org.epsda.common.aliyunoss.utils
 * Project Name: epsda-java-base
 */
public class OssFileUtil {

    private static final Logger log = LoggerFactory.getLogger(OssFileUtil.class);

    private final OSS ossClient;
    private final String bucketName;
    private final String accessUrlPrefix;

    /**
     * 构造阿里云 OSS 文件操作工具类
     *
     * @param ossClient  阿里云 OSS 客户端
     * @param properties 阿里云 OSS 配置属性
     */
    public OssFileUtil(OSS ossClient, AliyunOssProperties properties) {
        Assert.notNull(ossClient, "OSS client must not be null");
        Assert.notNull(properties, "AliyunOssProperties must not be null");
        Assert.hasText(properties.getBucketName(), "epsda.aliyun-oss.bucket-name must not be blank");
        Assert.hasText(properties.getEndpoint(), "epsda.aliyun-oss.endpoint must not be blank");

        this.ossClient = ossClient;
        this.bucketName = properties.getBucketName().trim();
        this.accessUrlPrefix = resolveAccessUrlPrefix(properties, this.bucketName);
    }

    /**
     * 上传 {@link MultipartFile} 到存储空间根目录
     *
     * @param file 待上传文件
     * @return 文件在 OSS 中的访问地址
     * @throws OssException 文件为空或上传失败时抛出
     */
    public String upload(MultipartFile file) {
        return upload(file, null);
    }

    /**
     * 上传 {@link MultipartFile} 到指定目录前缀下
     *
     * @param file      待上传文件
     * @param directory 存储目录前缀（如 {@code avatar} 或 {@code user/avatar}），为空时写入根目录
     * @return 文件在 OSS 中的访问地址
     * @throws OssException 文件为空、目录非法或上传失败时抛出
     */
    public String upload(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new OssException("上传文件不能为空");
        }
        String objectKey = buildObjectKey(directory, file.getOriginalFilename());
        ObjectMetadata metadata = new ObjectMetadata();
        if (StringUtils.hasText(file.getContentType())) {
            metadata.setContentType(file.getContentType());
        }
        if (file.getSize() >= 0L) {
            metadata.setContentLength(file.getSize());
        }

        try (InputStream inputStream = file.getInputStream()) {
            ossClient.putObject(bucketName, objectKey, inputStream, metadata);
            if (log.isDebugEnabled()) {
                log.debug("Uploaded OSS object, bucket={}, objectKey={}, contentLength={}",
                        bucketName, objectKey, file.getSize());
            }
            return accessUrlPrefix + "/" + objectKey;
        } catch (OSSException e) {
            log.error("OSS service error while uploading object, bucket={}, objectKey={}, errorCode={}, requestId={}",
                    bucketName, objectKey, e.getErrorCode(), e.getRequestId(), e);
            throw new OssException(e.getErrorCode(), "OSS 文件上传失败：" + e.getErrorMessage(), e);
        } catch (ClientException e) {
            log.error("OSS client error while uploading object, bucket={}, objectKey={}, errorCode={}",
                    bucketName, objectKey, e.getErrorCode(), e);
            throw new OssException(e.getErrorCode(), "OSS 客户端上传异常：" + e.getErrorMessage(), e);
        } catch (IOException e) {
            log.error("Failed to read MultipartFile stream, fileName={}", file.getOriginalFilename(), e);
            throw new OssException("读取上传文件流失败", e);
        }
    }

    /**
     * 从 OSS 下载文件并返回包含元数据与字节内容的封装对象
     *
     * @param fileUrlOrObjectKey 文件完整访问地址或 OSS 对象键
     * @return 下载得到的文件对象
     * @throws OssException 地址非法或下载失败时抛出
     */
    public OssFileObject download(String fileUrlOrObjectKey) {
        String objectKey = extractObjectKey(fileUrlOrObjectKey);
        try (OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
            InputStream inputStream = ossObject.getObjectContent()) {
            if (inputStream == null) {
                throw new OssException("OSS 文件内容为空");
            }
            byte[] content = inputStream.readAllBytes();
            ObjectMetadata metadata = ossObject.getObjectMetadata();
            String contentType = metadata != null && StringUtils.hasText(metadata.getContentType())
                    ? metadata.getContentType()
                    : AliyunOssConstants.DEFAULT_CONTENT_TYPE;
            return new OssFileObject(objectKey, extractFileName(objectKey), contentType, content);
        } catch (OSSException e) {
            log.error("OSS service error while downloading object, bucket={}, objectKey={}, errorCode={}, requestId={}",
                    bucketName, objectKey, e.getErrorCode(), e.getRequestId(), e);
            throw new OssException(e.getErrorCode(), "OSS 文件下载失败：" + e.getErrorMessage(), e);
        } catch (ClientException e) {
            log.error("OSS client error while downloading object, bucket={}, objectKey={}, errorCode={}",
                    bucketName, objectKey, e.getErrorCode(), e);
            throw new OssException(e.getErrorCode(), "OSS 客户端下载异常：" + e.getErrorMessage(), e);
        } catch (IOException e) {
            log.error("IO error while reading OSS object stream, bucket={}, objectKey={}", bucketName, objectKey, e);
            throw new OssException("OSS 文件内容读取失败", e);
        }
    }

    private String extractObjectKey(String fileUrlOrObjectKey) {
        if (!StringUtils.hasText(fileUrlOrObjectKey)) {
            throw new OssException("文件地址或对象键不能为空");
        }
        String trimmed = stripAfter(stripAfter(fileUrlOrObjectKey.trim(), '#'), '?');
        String rawKey;
        if (hasHttpScheme(trimmed)) {
            int schemeSeparatorIndex = trimmed.indexOf("://");
            int pathStartIndex = trimmed.indexOf('/', schemeSeparatorIndex + 3);
            if (pathStartIndex < 0) {
                throw new OssException("无法从文件地址解析对象键");
            }
            rawKey = trimmed.substring(pathStartIndex + 1);
        } else {
            rawKey = trimmed;
        }

        String objectKey = stripLeadingSlashes(rawKey);
        if (!StringUtils.hasText(objectKey)) {
            throw new OssException("无法从文件地址解析对象键");
        }
        return objectKey;
    }

    private String buildObjectKey(String directory, String originalFilename) {
        String normalizedDir = normalizeDirectory(directory);
        String safeFilename = sanitizeFilename(originalFilename);
        String uniqueName = UUID.randomUUID().toString().replace("-", "") + "_" + safeFilename;
        return normalizedDir.isEmpty() ? uniqueName : normalizedDir + "/" + uniqueName;
    }

    private String normalizeDirectory(String directory) {
        if (!StringUtils.hasText(directory)) {
            return "";
        }
        String[] segments = directory.trim().replace('\\', '/').split("/");
        StringBuilder builder = new StringBuilder();
        for (String segment : segments) {
            if (segment.isEmpty()) {
                continue;
            }
            if (".".equals(segment) || "..".equals(segment)) {
                throw new OssException("非法的存储目录路径");
            }
            if (!builder.isEmpty()) {
                builder.append('/');
            }
            builder.append(segment);
        }
        return builder.toString();
    }

    private String sanitizeFilename(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return AliyunOssConstants.DEFAULT_FILENAME;
        }
        String normalized = originalFilename.trim().replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        String baseName = lastSlash >= 0 ? normalized.substring(lastSlash + 1) : normalized;
        if (!StringUtils.hasText(baseName) || ".".equals(baseName) || "..".equals(baseName)) {
            return AliyunOssConstants.DEFAULT_FILENAME;
        }
        return baseName;
    }

    private String extractFileName(String objectKey) {
        int lastSlash = objectKey.lastIndexOf('/');
        return lastSlash >= 0 ? objectKey.substring(lastSlash + 1) : objectKey;
    }

    private String resolveAccessUrlPrefix(AliyunOssProperties properties, String resolvedBucketName) {
        if (StringUtils.hasText(properties.getCustomDomain())) {
            String domain = stripTrailingSlashes(properties.getCustomDomain().trim());
            return hasHttpScheme(domain) ? domain : AliyunOssConstants.HTTPS_PREFIX + domain;
        }

        String rawEndpoint = properties.getEndpoint().trim();
        String scheme = startsWithIgnoreCase(rawEndpoint, AliyunOssConstants.HTTP_PREFIX)
                ? AliyunOssConstants.HTTP_PREFIX
                : AliyunOssConstants.HTTPS_PREFIX;

        String host = rawEndpoint;
        int schemeSeparatorIndex = host.indexOf("://");
        if (schemeSeparatorIndex >= 0) {
            host = host.substring(schemeSeparatorIndex + 3);
        }
        int slashIndex = host.indexOf('/');
        if (slashIndex >= 0) {
            host = host.substring(0, slashIndex);
        }
        return scheme + resolvedBucketName + "." + host;
    }

    private static boolean hasHttpScheme(String value) {
        return startsWithIgnoreCase(value, AliyunOssConstants.HTTPS_PREFIX)
                || startsWithIgnoreCase(value, AliyunOssConstants.HTTP_PREFIX);
    }

    private static boolean startsWithIgnoreCase(String value, String prefix) {
        return value.length() >= prefix.length()
                && value.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static String stripAfter(String value, char delimiter) {
        int index = value.indexOf(delimiter);
        return index >= 0 ? value.substring(0, index) : value;
    }

    private static String stripLeadingSlashes(String value) {
        int start = 0;
        while (start < value.length() && value.charAt(start) == '/') {
            start++;
        }
        return value.substring(start);
    }

    private static String stripTrailingSlashes(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }
}
