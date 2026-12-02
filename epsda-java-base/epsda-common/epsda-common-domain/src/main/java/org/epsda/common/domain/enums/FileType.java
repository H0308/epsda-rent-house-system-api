package org.epsda.common.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.constants.AliyunOssConstants;

import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: OSS 文件类型枚举定义
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 14:15
 * Package Name: org.epsda.common.domain.enums
 * Project Name: epsda-java-base
 */
@Getter
@RequiredArgsConstructor
public enum FileType {

    /**
     * 图片文件
     */
    IMAGE("图片文件", AliyunOssConstants.SUPPORTED_IMAGE_EXTENSIONS, AliyunOssConstants.SUPPORTED_IMAGE_MIME);

    /**
     * 文件类型中文描述
     */
    private final String description;

    /**
     * 允许的文件扩展名集合（小写，包含前导点号）
     */
    private final Set<String> supportedExtensions;

    /**
     * 允许的 MIME 类型集合（小写）
     */
    private final Set<String> supportedMimeTypes;

    /**
     * 判断给定扩展名与 MIME 类型是否均属于当前文件类型
     *
     * @param normalizedExtension 标准化后的小写文件扩展名（如 {@code .png}）
     * @param normalizedMimeType  标准化后的小写 MIME 类型（如 {@code image/png}）
     * @return 校验是否通过
     */
    public boolean supports(String normalizedExtension, String normalizedMimeType) {
        return supportedExtensions.contains(normalizedExtension)
                && supportedMimeTypes.contains(normalizedMimeType);
    }
}
