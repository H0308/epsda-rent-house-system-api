package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.enums.ParamValueType;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数分页查询请求参数
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "系统参数分页查询请求")
public class ParamPageQueryRequest {

    @Min(value = SystemServiceConstants.DEFAULT_PAGE_NUM, message = "页码不能小于 1")
    @Schema(description = "当前页码，从 1 开始", defaultValue = "1")
    private long pageNum = SystemServiceConstants.DEFAULT_PAGE_NUM;

    @Min(value = SystemServiceConstants.DEFAULT_PAGE_NUM, message = "每页条数不能小于 1")
    @Max(value = SystemServiceConstants.MAX_PAGE_SIZE, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", defaultValue = "10")
    private long pageSize = SystemServiceConstants.DEFAULT_PAGE_SIZE;

    @Schema(description = "关键字前缀搜索（匹配参数键或参数名称）")
    private String keyword;

    @Schema(description = "值类型过滤（STRING、NUMBER、BOOLEAN、JSON）")
    private ParamValueType valueType;
}
