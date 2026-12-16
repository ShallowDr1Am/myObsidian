// 参考骨架·对照 dgw 缺陷 D3：取操作人的脏活集中到这一个类，业务代码一行都不用写。
package com.learn.workorder;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.server.ResponseStatusException;

/**
 * 参数解析器（Spring 在调用 controller 方法前，挨个问解析器「这个参数你认识吗、你会填吗」）。
 * 本类只认识一种参数：贴了 @Operator 注解的 String。
 *
 * 取值顺序：先读请求头 username，读不到再读 CMP-Header-Auth-Username（网关转发的登录头）。
 * 两个都没有就当没登录，直接抛 401，不让匿名请求混进业务层。
 *
 * 生活类比：机场安检口只认登机牌，没牌一律拦下；这里只认登录头，没头一律 401。
 */
public class OperatorArgumentResolver implements HandlerMethodArgumentResolver {

    private static final String HEADER_USERNAME = "username";
    private static final String HEADER_CMP_USERNAME = "CMP-Header-Auth-Username";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 只接管「贴了 @Operator 且类型是 String」的参数，别的参数一概不碰。
        return parameter.hasParameterAnnotation(Operator.class)
                && String.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        String username = webRequest.getHeader(HEADER_USERNAME);
        if (username == null || username.trim().isEmpty()) {
            username = webRequest.getHeader(HEADER_CMP_USERNAME);
        }
        if (username == null || username.trim().isEmpty()) {
            // ResponseStatusException 是 Spring 自带的「带状态码的异常」，抛出后自动回 401。
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录：请求头缺少操作人姓名");
        }
        return username.trim();
    }
}