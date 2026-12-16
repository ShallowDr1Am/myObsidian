// 参考骨架·对照 dgw 缺陷 D3：操作人姓名不再手动从请求里抠，改用注解自动递到手上。
package com.learn.workorder;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作人注解。贴在 controller 方法的 String 参数上，表示「这个参数要的是当前登录人姓名」。
 *
 * 生活类比：住酒店时前台直接把房卡递到你手上，不用你自己跑回前台问「我是谁、我住哪间」。
 * dgw 的老写法是每个方法里都手写一句 UserNameUtil.getUserName(req)，等于每个房间都自己跑前台；
 * 这里改成声明式（只声明「我要什么」，取值的脏活由 OperatorArgumentResolver 统一干）。
 *
 * Retention 必须是 RUNTIME：注解要活到程序运行时，Spring 才能在运行中读到它并帮忙注入。
 * Target 是 PARAMETER：这个注解只允许贴在方法参数上，贴别处编译就报错，防止误用。
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Operator {
}