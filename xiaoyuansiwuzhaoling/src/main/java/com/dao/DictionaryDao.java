package com.dao;

import com.entity.DictionaryEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.entity.view.DictionaryView;

/**
 * 字典表 Dao 接口
 *
 * @author
 */
public interface DictionaryDao extends BaseMapper<DictionaryEntity> {

   /**
    * 查询字典表视图列表数据
    *
    * @param page 分页对象，用于分页查询
    * @param params 查询参数集合，包含各种查询条件
    * @return 返回符合条件的字典视图对象列表
    */
   List<DictionaryView> selectListView(Pagination page,@Param("params")Map<String,Object> params);

}
