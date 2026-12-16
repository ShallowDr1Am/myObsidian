// 参考骨架·对照 dgw 缺陷 D3：解析器写好了还要在这里登记，Spring 才认识它；顺带打开定时开关（配合 pollTask）。
package com.learn.workorder;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类。只做两件事：
 * 1. 把 OperatorArgumentResolver 登记进 Spring MVC 的解析器名单（不登记就等于写了工牌没去门卫处备案，进不了门）。
 * 2. @EnableScheduling 打开定时任务总开关，WorkorderPollTask 的 @Scheduled 才会真的跑。
 *
 * 生活类比：这页纸像小区物业的「登记表」，新来的快递员（解析器）和保洁排班（定时任务）都要先在这登记。
 */
@Configuration
@EnableScheduling
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        // 解析器无状态（不存任何会话数据），直接 new 一个即可，全局共用。
        resolvers.add(new OperatorArgumentResolver());
    }
}