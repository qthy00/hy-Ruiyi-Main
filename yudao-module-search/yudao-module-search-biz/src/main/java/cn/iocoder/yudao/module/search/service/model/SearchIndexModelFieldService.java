package cn.iocoder.yudao.module.search.service.model;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 索引模型字段 Service 接口
 *
 * @author Lilia
 */
public interface SearchIndexModelFieldService {

    /**
     * 创建索引模型字段
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createIndexModelField(@Valid SearchIndexModelFieldSaveReqVO createReqVO);

    /**
     * 更新索引模型字段
     *
     * @param updateReqVO 更新信息
     */
    void updateIndexModelField(@Valid SearchIndexModelFieldSaveReqVO updateReqVO);

    /**
     * 删除索引模型字段
     *
     * @param id 编号
     */
    void deleteIndexModelField(Long id);

    /**
     * 获得索引模型字段
     *
     * @param id 编号
     * @return 索引模型字段
     */
    SearchIndexModelFieldDO getIndexModelField(Long id);

    /**
     * 获得索引模型字段分页
     *
     * @param pageReqVO 分页查询
     * @return 索引模型字段分页
     */
    PageResult<SearchIndexModelFieldDO> getIndexModelFieldPage(SearchIndexModelFieldPageReqVO pageReqVO);

}