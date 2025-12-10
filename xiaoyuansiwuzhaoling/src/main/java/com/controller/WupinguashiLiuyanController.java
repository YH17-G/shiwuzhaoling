
package com.controller;

import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.text.SimpleDateFormat;
import com.alibaba.fastjson.JSONObject;
import java.util.*;
import org.springframework.beans.BeanUtils;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.context.ContextLoader;
import javax.servlet.ServletContext;
import com.service.TokenService;
import com.utils.*;
import java.lang.reflect.InvocationTargetException;

import com.service.DictionaryService;
import org.apache.commons.lang3.StringUtils;
import com.annotation.IgnoreAuth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.entity.*;
import com.entity.view.*;
import com.service.*;
import com.utils.PageUtils;
import com.utils.R;
import com.alibaba.fastjson.*;

/**
 * 物品挂失留言控制器
 * 提供物品挂失相关的留言功能接口，包括前后端列表展示、详情查看、新增、修改、删除等操作
 * @author
 * @email
 */
@RestController
@Controller
@RequestMapping("/wupinguashiLiuyan")
public class WupinguashiLiuyanController {
    private static final Logger logger = LoggerFactory.getLogger(WupinguashiLiuyanController.class);

    @Autowired
    private WupinguashiLiuyanService wupinguashiLiuyanService;


    @Autowired
    private TokenService tokenService;
    @Autowired
    private DictionaryService dictionaryService;

    //级联表service
    @Autowired
    private WupinguashiService wupinguashiService;
    @Autowired
    private YonghuService yonghuService;



    /**
     * 后端分页查询物品挂失留言列表
     * 根据用户角色进行数据权限控制，用户只能查看自己的留言记录
     * @param params 查询参数集合，包含分页信息和查询条件
     * @param request HTTP请求对象，用于获取用户会话信息
     * @return 返回分页查询结果，包含留言列表数据和分页信息
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("page方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));
        String role = String.valueOf(request.getSession().getAttribute("role"));
        if(StringUtil.isEmpty(role))
            return R.error(511,"权限为空");
        else if("用户".equals(role))
            params.put("yonghuId",request.getSession().getAttribute("userId"));
        if(params.get("orderBy")==null || params.get("orderBy")==""){
            params.put("orderBy","id");
        }
        PageUtils page = wupinguashiLiuyanService.queryPage(params);

        //字典表数据转换
        List<WupinguashiLiuyanView> list =(List<WupinguashiLiuyanView>)page.getList();
        for(WupinguashiLiuyanView c:list){
            //修改对应字典表字段
            dictionaryService.dictionaryConvert(c, request);
        }
        return R.ok().put("data", page);
    }

    /**
     * 后端查询物品挂失留言详情
     * 获取指定ID的留言详细信息，并关联查询物品挂失和用户信息
     * @param id 留言记录ID
     * @param request HTTP请求对象
     * @return 返回留言详情数据，包含关联的物品和用户信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id, HttpServletRequest request){
        logger.debug("info方法:,,Controller:{},,id:{}",this.getClass().getName(),id);
        WupinguashiLiuyanEntity wupinguashiLiuyan = wupinguashiLiuyanService.selectById(id);
        if(wupinguashiLiuyan !=null){
            //entity转view
            WupinguashiLiuyanView view = new WupinguashiLiuyanView();
            BeanUtils.copyProperties( wupinguashiLiuyan , view );//把实体数据重构到view中

            //级联表
            WupinguashiEntity wupinguashi = wupinguashiService.selectById(wupinguashiLiuyan.getWupinguashiId());
            if(wupinguashi != null){
                BeanUtils.copyProperties( wupinguashi , view ,new String[]{ "id", "createDate"});//把级联的数据添加到view中,并排除id和创建时间字段
                view.setWupinguashiId(wupinguashi.getId());
            }
            //级联表
            YonghuEntity yonghu = yonghuService.selectById(wupinguashiLiuyan.getYonghuId());
            if(yonghu != null){
                BeanUtils.copyProperties( yonghu , view ,new String[]{ "id", "createDate"});//把级联的数据添加到view中,并排除id和创建时间字段
                view.setYonghuId(yonghu.getId());
            }
            //修改对应字典表字段
            dictionaryService.dictionaryConvert(view, request);
            return R.ok().put("data", view);
        }else {
            return R.error(511,"查不到数据");
        }

    }

    /**
     * 后端保存物品挂失留言
     * 新增一条物品挂失留言记录，自动设置当前用户ID和创建时间
     * @param wupinguashiLiuyan 待保存的留言实体对象
     * @param request HTTP请求对象，用于获取用户会话信息
     * @return 返回操作结果状态
     */
    @RequestMapping("/save")
    public R save(@RequestBody WupinguashiLiuyanEntity wupinguashiLiuyan, HttpServletRequest request){
        logger.debug("save方法:,,Controller:{},,wupinguashiLiuyan:{}",this.getClass().getName(),wupinguashiLiuyan.toString());

        String role = String.valueOf(request.getSession().getAttribute("role"));
        if(StringUtil.isEmpty(role))
            return R.error(511,"权限为空");
        else if("用户".equals(role))
            wupinguashiLiuyan.setYonghuId(Integer.valueOf(String.valueOf(request.getSession().getAttribute("userId"))));

        wupinguashiLiuyan.setInsertTime(new Date());
        wupinguashiLiuyan.setCreateTime(new Date());
        wupinguashiLiuyanService.insert(wupinguashiLiuyan);
        return R.ok();
    }

    /**
     * 后端修改物品挂失留言
     * 更新指定的物品挂失留言记录，检查数据唯一性并更新修改时间
     * @param wupinguashiLiuyan 待更新的留言实体对象
     * @param request HTTP请求对象
     * @return 返回操作结果状态
     */
    @RequestMapping("/update")
    public R update(@RequestBody WupinguashiLiuyanEntity wupinguashiLiuyan, HttpServletRequest request){
        logger.debug("update方法:,,Controller:{},,wupinguashiLiuyan:{}",this.getClass().getName(),wupinguashiLiuyan.toString());

        String role = String.valueOf(request.getSession().getAttribute("role"));
//        if(StringUtil.isEmpty(role))
//            return R.error(511,"权限为空");
//        else if("用户".equals(role))
//            wupinguashiLiuyan.setYonghuId(Integer.valueOf(String.valueOf(request.getSession().getAttribute("userId"))));
        //根据字段查询是否有相同数据
        Wrapper<WupinguashiLiuyanEntity> queryWrapper = new EntityWrapper<WupinguashiLiuyanEntity>()
                .eq("id",0)
                ;

        logger.info("sql语句:"+queryWrapper.getSqlSegment());
        WupinguashiLiuyanEntity wupinguashiLiuyanEntity = wupinguashiLiuyanService.selectOne(queryWrapper);
        wupinguashiLiuyan.setUpdateTime(new Date());
        if(wupinguashiLiuyanEntity==null){
            //  String role = String.valueOf(request.getSession().getAttribute("role"));
            //  if("".equals(role)){
            //      wupinguashiLiuyan.set
            //  }
            wupinguashiLiuyanService.updateById(wupinguashiLiuyan);//根据id更新
            return R.ok();
        }else {
            return R.error(511,"表中有相同数据");
        }
    }

    /**
     * 删除物品挂失留言记录
     * 批量删除指定ID的物品挂失留言记录
     * @param ids 待删除的留言记录ID数组
     * @return 返回操作结果状态
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Integer[] ids){
        logger.debug("delete:,,Controller:{},,ids:{}",this.getClass().getName(),ids.toString());
        wupinguashiLiuyanService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }


    /**
     * 批量导入物品挂失留言数据
     * 从Excel文件中批量导入物品挂失留言数据
     * @param fileName Excel文件名
     * @return 返回操作结果状态
     */
    @RequestMapping("/batchInsert")
    public R save( String fileName){
        logger.debug("batchInsert方法:,,Controller:{},,fileName:{}",this.getClass().getName(),fileName);
        try {
            List<WupinguashiLiuyanEntity> wupinguashiLiuyanList = new ArrayList<>();//上传的东西
            Map<String, List<String>> seachFields= new HashMap<>();//要查询的字段
            Date date = new Date();
            int lastIndexOf = fileName.lastIndexOf(".");
            if(lastIndexOf == -1){
                return R.error(511,"该文件没有后缀");
            }else{
                String suffix = fileName.substring(lastIndexOf);
                if(!".xls".equals(suffix)){
                    return R.error(511,"只支持后缀为xls的excel文件");
                }else{
                    URL resource = this.getClass().getClassLoader().getResource("static/upload/" + fileName);//获取文件路径
                    File file = new File(resource.getFile());
                    if(!file.exists()){
                        return R.error(511,"找不到上传文件，请联系管理员");
                    }else{
                        List<List<String>> dataList = PoiUtil.poiImport(file.getPath());//读取xls文件
                        dataList.remove(0);//删除第一行，因为第一行是提示
                        for(List<String> data:dataList){
                            //循环
                            WupinguashiLiuyanEntity wupinguashiLiuyanEntity = new WupinguashiLiuyanEntity();
//                            wupinguashiLiuyanEntity.setWupinguashiId(Integer.valueOf(data.get(0)));   //物品 要改的
//                            wupinguashiLiuyanEntity.setYonghuId(Integer.valueOf(data.get(0)));   //用户 要改的
//                            wupinguashiLiuyanEntity.setWupinguashiLiuyanText(data.get(0));                    //留言内容 要改的
//                            wupinguashiLiuyanEntity.setReplyText(data.get(0));                    //回复内容 要改的
//                            wupinguashiLiuyanEntity.setInsertTime(date);//时间
//                            wupinguashiLiuyanEntity.setUpdateTime(new Date(data.get(0)));          //回复时间 要改的
//                            wupinguashiLiuyanEntity.setCreateTime(date);//时间
                            wupinguashiLiuyanList.add(wupinguashiLiuyanEntity);


                            //把要查询是否重复的字段放入map中
                        }

                        //查询是否重复
                        wupinguashiLiuyanService.insertBatch(wupinguashiLiuyanList);
                        return R.ok();
                    }
                }
            }
        }catch (Exception e){
            return R.error(511,"批量插入数据异常，请联系管理员");
        }
    }





    /**
     * 前端分页查询物品挂失留言列表
     * 提供给前端使用的分页查询接口，无需认证即可访问
     * @param params 查询参数集合，包含分页信息和查询条件
     * @param request HTTP请求对象
     * @return 返回分页查询结果，包含留言列表数据和分页信息
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, HttpServletRequest request){
        logger.debug("list方法:,,Controller:{},,params:{}",this.getClass().getName(),JSONObject.toJSONString(params));

        // 没有指定排序字段就默认id倒序
        if(StringUtil.isEmpty(String.valueOf(params.get("orderBy")))){
            params.put("orderBy","id");
        }
        PageUtils page = wupinguashiLiuyanService.queryPage(params);

        //字典表数据转换
        List<WupinguashiLiuyanView> list =(List<WupinguashiLiuyanView>)page.getList();
        for(WupinguashiLiuyanView c:list)
            dictionaryService.dictionaryConvert(c, request); //修改对应字典表字段
        return R.ok().put("data", page);
    }

    /**
     * 前端查询物品挂失留言详情
     * 提供给前端使用的详情查询接口，获取指定ID的留言详细信息
     * @param id 留言记录ID
     * @param request HTTP请求对象
     * @return 返回留言详情数据，包含关联的物品和用户信息
     */
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id, HttpServletRequest request){
        logger.debug("detail方法:,,Controller:{},,id:{}",this.getClass().getName(),id);
        WupinguashiLiuyanEntity wupinguashiLiuyan = wupinguashiLiuyanService.selectById(id);
        if(wupinguashiLiuyan !=null){


            //entity转view
            WupinguashiLiuyanView view = new WupinguashiLiuyanView();
            BeanUtils.copyProperties( wupinguashiLiuyan , view );//把实体数据重构到view中

            //级联表
            WupinguashiEntity wupinguashi = wupinguashiService.selectById(wupinguashiLiuyan.getWupinguashiId());
            if(wupinguashi != null){
                BeanUtils.copyProperties( wupinguashi , view ,new String[]{ "id", "createDate"});//把级联的数据添加到view中,并排除id和创建时间字段
                view.setWupinguashiId(wupinguashi.getId());
            }
            //级联表
            YonghuEntity yonghu = yonghuService.selectById(wupinguashiLiuyan.getYonghuId());
            if(yonghu != null){
                BeanUtils.copyProperties( yonghu , view ,new String[]{ "id", "createDate"});//把级联的数据添加到view中,并排除id和创建时间字段
                view.setYonghuId(yonghu.getId());
            }
            //修改对应字典表字段
            dictionaryService.dictionaryConvert(view, request);
            return R.ok().put("data", view);
        }else {
            return R.error(511,"查不到数据");
        }
    }


    /**
     * 前端新增物品挂失留言
     * 提供给前端使用的新增留言接口，自动设置创建时间和插入时间
     * @param wupinguashiLiuyan 待保存的留言实体对象
     * @param request HTTP请求对象
     * @return 返回操作结果状态
     */
    @RequestMapping("/add")
    public R add(@RequestBody WupinguashiLiuyanEntity wupinguashiLiuyan, HttpServletRequest request){
        logger.debug("add方法:,,Controller:{},,wupinguashiLiuyan:{}",this.getClass().getName(),wupinguashiLiuyan.toString());
        wupinguashiLiuyan.setInsertTime(new Date());
        wupinguashiLiuyan.setCreateTime(new Date());
        wupinguashiLiuyanService.insert(wupinguashiLiuyan);
        return R.ok();
    }


}
