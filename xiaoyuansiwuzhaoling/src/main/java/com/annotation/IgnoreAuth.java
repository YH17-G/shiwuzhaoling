package com.annotation;

import java.lang.annotation.*;

/**
 * 忽略Token验证注解
 * 用于标记Controller中的方法，使其跳过JWT Token身份验证
 */
@Target(ElementType.METHOD)  // 注解作用范围：方法级别
@Retention(RetentionPolicy.RUNTIME)  // 注解生命周期：运行时保留，可通过反射获取
@Documented  // 注解会被包含在JavaDoc文档中
public @interface IgnoreAuth {

}
