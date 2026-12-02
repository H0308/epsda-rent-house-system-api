package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.epsda.common.domain.constants.CoreConstants;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志分页查询请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:10
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "操作日志分页查询请求")
public class OperLogPageQueryRequest {

    @Min(value = SystemServiceConstants.DEFAULT_PAGE_NUM, message = "页码不能小于 1")
    @Schema(description = "当前页码，从 1 开始", defaultValue = "1")
    private long pageNum = SystemServiceConstants.DEFAULT_PAGE_NUM;

    @Min(value = SystemServiceConstants.DEFAULT_PAGE_NUM, message = "每页条数不能小于 1")
    @Max(value = SystemServiceConstants.MAX_PAGE_SIZE, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", defaultValue = "10")
    private long pageSize = SystemServiceConstants.DEFAULT_PAGE_SIZE;

    @Schema(description = "来源微服务名称（精确匹配，例如 epsda-auth-service）")
    private String serviceName;

    @Schema(description = "业务模块名称（前缀搜索）")
    private String module;

    @Schema(description = "操作类型编码（例如 CREATE/UPDATE/DELETE/LOGIN/LOGOUT）")
    private String operType;

    @Schema(description = "操作人账号体系（admin / user / anonymous）")
    private String operatorType;

    @Schema(description = "操作人账号 ID")
    private Long operatorId;

    @Schema(description = "操作人关键字前缀搜索（匹配账号邮箱或昵称）")
    private String operatorKeyword;

    @Schema(description = "操作结果状态（1 成功，0 失败）")
    private Integer status;

    @Schema(description = "链路追踪标识（精确匹配）")
    private String traceId;

    @DateTimeFormat(pattern = CoreConstants.DATE_TIME_PATTERN)
    @Schema(description = "操作开始时间（含，格式 yyyy-MM-dd HH:mm:ss）", example = "2026-11-28 00:00:00")
    private LocalDateTime startTime;

    @DateTimeFormat(pattern = CoreConstants.DATE_TIME_PATTERN)
    @Schema(description = "操作结束时间（含，格式 yyyy-MM-dd HH:mm:ss）", example = "2026-11-28 23:59:59")
    private LocalDateTime endTime;
}
