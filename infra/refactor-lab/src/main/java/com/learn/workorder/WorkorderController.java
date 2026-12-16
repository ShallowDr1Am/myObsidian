// 参考骨架·对照 dgw 缺陷 D1（god class 拆小类）：本文件只管「接请求、转手交给 service」，一行业务逻辑都不写。
// 同时体现 D2（@Valid 统一校验）与 D3（@Operator 自动注入操作人）。
package com.learn.workorder;

import java.util.Collections;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工单申请入口。dgw 把 2984 行全塞一个类（god class，上帝类：什么都管的巨无霸），
 * 这里拆成四个小类各管一摊：本类管接单，WorkorderApplyService 管落库，
 * WorkorderPollTask 管定时补偿，YtCallbackController 管收回调。
 * 生活类比：饭馆把「迎宾、炒菜、传菜、收银」分成四个岗位，而不是一个巨人从头干到尾。
 */
@RestController
@RequestMapping("/domain")
public class WorkorderController {

    private final WorkorderApplyService applyService;

    // 构造器注入（Spring 推荐的装配方式：依赖从构造器递进来，缺了启动就报错，好排查）。
    public WorkorderController(WorkorderApplyService applyService) {
        this.applyService = applyService;
    }

    /**
     * 提交域名申请。
     * @Valid：触发 DTO 上的注解校验，不合格直接 400，业务方法根本不会执行（D2）。
     * @Operator：操作人姓名由解析器从请求头取好递进来，方法体里不用再碰 request（D3）。
     */
    @PostMapping("/apply")
    public Map<String, Object> apply(@Valid @RequestBody WorkorderApplyDto dto,
                                     @Operator String operator) {
        Long workorderId = applyService.apply(dto, operator);
        return Collections.singletonMap("workorderId", workorderId);
    }
}