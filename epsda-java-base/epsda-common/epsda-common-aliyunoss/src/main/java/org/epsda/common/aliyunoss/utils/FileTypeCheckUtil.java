package org.epsda.common.aliyunoss.utils;

import org.epsda.common.bizexception.exception.OssException;
import org.epsda.common.domain.enums.FileType;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

/**
 * Created with IntelliJ IDEA.
 * Description: 上传文件类型校验工具类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 13:57
 * Package Name: org.epsda.common.aliyunoss.utils
 * Project Name: epsda-java-base
 */
public final class FileTypeCheckUtil {

    private FileTypeCheckUtil() {
    }

    /**
     * 校验上传文件的扩展名与 MIME 类型是否符合目标文件类型要求
     *
     * @param file     待校验的上传文件
     * @param fileType 期望的文件类型枚举
     * @throws OssException 文件为空、缺少扩展名或类型不匹配时抛出
     */
    public static void validateFileType(MultipartFile file, FileType fileType) {
        if (file == null || file.isEmpty()) {
            throw new OssException("上传文件不能为空");
        }
        if (fileType == null) {
            throw new OssException("目标文件类型不能为空");
        }

        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)) {
            throw new OssException("文件名不能为空");
        }

        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new OssException("无法确定文件扩展名");
        }
        String fileExtension = filename.substring(dotIndex).toLowerCase(Locale.ROOT);

        String normalizedContentType = normalizeContentType(file.getContentType());
        if (!StringUtils.hasText(normalizedContentType)) {
            throw new OssException("文件 MIME 类型不能为空");
        }

        if (!fileType.supports(fileExtension, normalizedContentType)) {
            throw new OssException("文件类型或内容不匹配，仅支持" + fileType.getDescription());
        }
    }

    /**
     * 去除 MIME 类型中可能携带的参数（如 {@code ; charset=utf-8}）并转为小写
     *
     * @param contentType 原始 Content-Type
     * @return 标准化后的 MIME 类型，为空时返回 {@code null}
     */
    private static String normalizeContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return null;
        }
        int semicolonIndex = contentType.indexOf(';');
        String mainType = semicolonIndex >= 0 ? contentType.substring(0, semicolonIndex) : contentType;
        return mainType.trim().toLowerCase(Locale.ROOT);
    }
}
