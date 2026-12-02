package org.epsda.common.aliyunoss.model;

import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 从阿里云 OSS 下载的文件内容及元数据封装对象
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 13:57
 * Package Name: org.epsda.common.aliyunoss.model
 * Project Name: epsda-java-base
 */
@Getter
public class OssFileObject {

    /**
     * OSS 中的完整对象键（如 {@code avatar/xxx_photo.png}）
     */
    private final String objectKey;

    /**
     * 从对象键末尾提取的文件名
     */
    private final String fileName;

    /**
     * 文件的 MIME 内容类型
     */
    private final String contentType;

    /**
     * 文件二进制内容
     */
    private final byte[] content;

    /**
     * 构造 OSS 下载文件对象
     *
     * @param objectKey   OSS 对象键
     * @param fileName    文件名
     * @param contentType MIME 内容类型
     * @param content     文件字节数组
     */
    public OssFileObject(String objectKey, String fileName, String contentType, byte[] content) {
        this.objectKey = objectKey;
        this.fileName = fileName;
        this.contentType = contentType;
        this.content = content != null ? content : new byte[0];
    }

    /**
     * 获取文件字节长度
     *
     * @return 文件字节数
     */
    public int getContentLength() {
        return content.length;
    }

    @Override
    public String toString() {
        return "OssFileObject{"
                + "objectKey='" + objectKey + '\''
                + ", fileName='" + fileName + '\''
                + ", contentType='" + contentType + '\''
                + ", contentLength=" + content.length
                + '}';
    }
}
