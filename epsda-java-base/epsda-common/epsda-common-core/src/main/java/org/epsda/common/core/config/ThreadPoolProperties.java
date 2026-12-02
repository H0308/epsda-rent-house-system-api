package org.epsda.common.core.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共异步任务线程池配置属性
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 22:43
 * Package Name: org.epsda.common.core.config
 * Project Name: epsda-java-base
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "epsda.thread-pool")
public class ThreadPoolProperties {

    /** 核心线程数。 */
    private int corePoolSize = 5;

    /** 最大线程数。 */
    private int maxPoolSize = 100;

    /** 等待队列容量。 */
    private int queueCapacity = 100;

    /** 超出核心线程数的空闲线程存活时间，单位为秒。 */
    private int keepAliveSeconds = 60;

    /** 线程名称前缀。 */
    private String threadNamePrefix = "epsda-async-";

    /** 线程池拒绝新任务时采用的策略。 */
    private RejectionPolicy rejectionPolicy = RejectionPolicy.ABORT;

    /** 应用关闭时等待任务完成的时长，单位为秒。 */
    private int awaitTerminationSeconds = 30;

    @Getter
    @RequiredArgsConstructor
    public enum RejectionPolicy {
        ABORT(new ThreadPoolExecutor.AbortPolicy()),
        CALLER_RUNS(new ThreadPoolExecutor.CallerRunsPolicy()),
        DISCARD(new ThreadPoolExecutor.DiscardPolicy()),
        DISCARD_OLDEST(new ThreadPoolExecutor.DiscardOldestPolicy());

        private final RejectedExecutionHandler handler;
    }
}
