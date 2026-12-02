package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.EnableStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 通用分页查询请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "通用分页查询请求")
public class PageQueryRequest {

    @Min(value = AuthConstants.DEFAULT_PAGE_NUM, message = "页码不能小于 1")
    @Schema(description = "当前页码，从 1 开始", defaultValue = "1")
    private long pageNum = AuthConstants.DEFAULT_PAGE_NUM;

    @Min(value = AuthConstants.DEFAULT_PAGE_NUM, message = "每页条数不能小于 1")
    @Max(value = AuthConstants.MAX_PAGE_SIZE, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", defaultValue = "10")
    private long pageSize = AuthConstants.DEFAULT_PAGE_SIZE;

    @Schema(description = "关键字前缀搜索（如邮箱、用户名、昵称或编码）")
    private String keyword;

    @Schema(description = "状态过滤（ENABLED 正常，DISABLED 禁用）")
    private EnableStatus status;
}
