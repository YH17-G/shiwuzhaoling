package com.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

import com.interceptor.AuthorizationInterceptor;

/**
 * 拦截器配置类
 * 配置权限拦截器和静态资源访问路径
 */
@Configuration  // 声明为Spring配置类
public class InterceptorConfig extends WebMvcConfigurationSupport{

	/**
	 * 创建权限拦截器Bean实例
	 * @return AuthorizationInterceptor 权限拦截器实例
	 */
	@Bean
	public AuthorizationInterceptor getAuthorizationInterceptor() {
		return new AuthorizationInterceptor();
	}

	/**
	 * 注册拦截器并配置拦截路径
	 * 拦截所有请求路径，排除/static/**路径
	 * @param registry 拦截器注册器
	 */
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(getAuthorizationInterceptor()).addPathPatterns("/**").excludePathPatterns("/static/**");
		super.addInterceptors(registry);
	}

	/**
	 * springboot 2.0配置WebMvcConfigurationSupport之后，会导致默认配置被覆盖，要访问静态资源需要重写addResourceHandlers方法
	 * 配置静态资源访问路径映射
	 * @param registry 资源处理器注册器
	 */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/**")
				.addResourceLocations("classpath:/resources/")
				.addResourceLocations("classpath:/static/")
				.addResourceLocations("classpath:/admin/")
				.addResourceLocations("classpath:/img/")
				.addResourceLocations("classpath:/front/")
				.addResourceLocations("classpath:/public/");
		super.addResourceHandlers(registry);
	}
}
