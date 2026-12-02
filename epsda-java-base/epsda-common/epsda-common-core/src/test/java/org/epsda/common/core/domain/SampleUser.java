package org.epsda.common.core.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * Created with IntelliJ IDEA.
 * Description: JsonUtil 测试用用户实体类
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 18:40
 * Package Name: org.epsda.common.core.domain
 * Project Name: epsda-java-base
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleUser {

    private Long id;

    private String name;

    private String nickname;

    @JsonIgnore
    private String secret;

    private LocalDateTime createdAt;

    private LocalDate birthDate;

    private LocalTime alarmTime;

    private Date legacyDate;
}
