package com.model.enums;

import java.io.Serializable;

import com.baomidou.mybatisplus.enums.IEnum;

/**
 * 必须现在 IEnum 配置 该包扫描自动注入，查看文件 spring-mybatis.xml 参数 typeEnumsPackage
 */
public enum TypeEnum implements IEnum {
    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final int value;
    private final String desc;

    /**
     * 构造函数
     * @param value 枚举值
     * @param desc 枚举描述
     */
    TypeEnum(final int value, final String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * 获取枚举值
     * @return 返回枚举的数值
     */
    @Override
    public Serializable getValue() {
        return this.value;
    }

    /**
     * 获取枚举描述
     * Jackson 注解为 JsonValue 返回中文 json 描述
     * @return 返回枚举的描述信息
     */
    public String getDesc() {
        return this.desc;
    }
}
