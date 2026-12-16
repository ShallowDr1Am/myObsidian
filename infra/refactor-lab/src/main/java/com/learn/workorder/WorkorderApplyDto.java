// 参考骨架·对照 dgw 缺陷 D2：入参校验不再手写 if-else，改用 Bean Validation 注解（声明式校验）。
package com.learn.workorder;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

/**
 * 域名工单申请入参。
 *
 * Bean Validation（Java 的标准校验规范，注解写规矩、框架统一执行）：
 * 字段上贴注解声明「不许空」，controller 参数前加 @Valid，Spring 进门时统一检查。
 * 生活类比：像机场统一安检门，所有旅客过同一道门；dgw 老写法是每个登机口自己手检（手写 if-else），
 * 检得不一致还容易漏检。
 *
 * NotBlank 与 NotEmpty 的区别（同句译白）：
 * NotBlank 管字符串，null、空串、纯空格都不行；NotEmpty 管集合，null 或一个元素都没有不行。
 */
public class WorkorderApplyDto {

    /** 要申请的域名，例如 api.example.com。 */
    @NotBlank(message = "域名不能为空")
    private String domainName;

    /** 申请理由，审批人要看。 */
    @NotBlank(message = "申请理由不能为空")
    private String reason;

    /** 审批人列表，至少一个人。 */
    @NotEmpty(message = "审批人至少填一个")
    private List<String> approverList;

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<String> getApproverList() {
        return approverList;
    }

    public void setApproverList(List<String> approverList) {
        this.approverList = approverList;
    }
}