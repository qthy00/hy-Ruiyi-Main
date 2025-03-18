package cn.iocoder.yudao.module.search.service.model;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 索引模型 Service 接口
 *
 * @author Lilia
 */
public interface SearchIndexModelService {

    /**
     * 创建索引模型
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createIndexModel(@Valid SearchIndexModelSaveReqVO createReqVO);

    /**
     * 更新索引模型
     *
     * @param updateReqVO 更新信息
     */
    void updateIndexModel(@Valid SearchIndexModelSaveReqVO updateReqVO);

    /**
     * 删除索引模型
     *
     * @param id 编号
     */
    void deleteIndexModel(Long id);

    /**
     * 获得索引模型
     *
     * @param id 编号
     * @return 索引模型
     */
    SearchIndexModelDO getIndexModel(Long id);

    /**
     * 获得索引模型分页
     *
     * @param pageReqVO 分页查询
     * @return 索引模型分页
     */
    PageResult<SearchIndexModelDO> getIndexModelPage(SearchIndexModelPageReqVO pageReqVO);

}