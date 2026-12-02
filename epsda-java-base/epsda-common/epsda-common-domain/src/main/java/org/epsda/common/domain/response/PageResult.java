package org.epsda.common.domain.response;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 通用分页响应结构
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 22:34
 * Package Name: org.epsda.common.domain.response
 * Project Name: epsda-java-base
 *
 * @param pageNum  当前页码，从 1 开始
 * @param pageSize 每页条数
 * @param total    符合查询条件的总记录数
 * @param records  当前页记录，无记录时传入空列表
 * @param <T>      单条记录的数据类型
 */
public record PageResult<T>(
        long pageNum,
        long pageSize,
        long total,
        List<T> records
) {
}
