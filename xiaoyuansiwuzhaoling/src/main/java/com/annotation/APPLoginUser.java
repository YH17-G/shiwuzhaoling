package com.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 登录用户信息注解
 * 用于标识Controller方法参数，自动注入当前登录的APP用户信息
 */
@Target(ElementType.PARAMETER)  // 注解作用范围：方法参数
@Retention(RetentionPolicy.RUNTIME)  // 注解生命周期：运行时保留，可通过反射获取
public @interface APPLoginUser {

}
