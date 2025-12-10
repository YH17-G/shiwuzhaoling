package com.controller;


import java.util.Arrays;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ConfigEntity;
import com.service.ConfigService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.ValidatorUtils;

/**
 * 配置管理控制器，用于处理系统配置相关的请求操作。
 */
@RequestMapping("config")
@RestController
public class ConfigController{

    @Autowired
    private ConfigService configService;

    /**
     * 分页查询配置列表
     *
     * @param params 查询参数集合，包括分页信息等
     * @param config 配置实体对象，用于构建查询条件
     * @return 返回分页结果数据，封装在R对象中
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,ConfigEntity config){
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
        PageUtils page = configService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
     * 获取所有配置列表（无需认证）
     *
     * @param params 查询参数集合
     * @param config 配置实体对象，用于构建查询条件
     * @return 返回分页结果数据，封装在R对象中
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,ConfigEntity config){
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
        PageUtils page = configService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
     * 根据ID获取配置信息
     *
     * @param id 配置记录的唯一标识符
     * @return 返回指定ID的配置信息，封装在R对象中
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") String id){
        ConfigEntity config = configService.selectById(id);
        return R.ok().put("data", config);
    }

    /**
     * 根据ID获取配置详细信息（无需认证）
     *
     * @param id 配置记录的唯一标识符
     * @return 返回指定ID的配置详细信息，封装在R对象中
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") String id){
        ConfigEntity config = configService.selectById(id);
        return R.ok().put("data", config);
    }

    /**
     * 根据名称获取配置信息
     *
     * @param name 配置项名称
     * @return 返回与给定名称匹配的第一个配置项信息，封装在R对象中
     */
    @RequestMapping("/info")
    public R infoByName(@RequestParam String name){
        ConfigEntity config = configService.selectOne(new EntityWrapper<ConfigEntity>().eq("name", "faceFile"));
        return R.ok().put("data", config);
    }

    /**
     * 保存新的配置信息
     *
     * @param config 待保存的配置实体对象
     * @return 操作成功则返回OK状态码及消息
     */
    @PostMapping("/save")
    public R save(@RequestBody ConfigEntity config){
//    	ValidatorUtils.validateEntity(config);
        configService.insert(config);
        return R.ok();
    }

    /**
     * 更新已有的配置信息
     *
     * @param config 包含更新内容的配置实体对象
     * @return 操作成功则返回OK状态码及消息
     */
    @RequestMapping("/update")
    public R update(@RequestBody ConfigEntity config){
//        ValidatorUtils.validateEntity(config);
        configService.updateById(config);//全部更新
        return R.ok();
    }

    /**
     * 批量删除配置信息
     *
     * @param ids 要删除的配置记录ID数组
     * @return 操作成功则返回OK状态码及消息
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        configService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}

