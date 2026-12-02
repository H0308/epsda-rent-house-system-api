package org.epsda.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description: JsonUtil 测试用泛型包装实体类
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 18:40
 * Package Name: org.epsda.common.core.domain
 * Project Name: epsda-java-base
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleResult<T> {

    private Integer code;

    private String message;

    private T data;
}
