package cn.iocoder.yudao.module.search.service.model;

import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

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
    Long createIndexModel(@Valid SearchModelReqVO createReqVO);

    /**
     * 删除索引模型
     *
     * @param ids 编号
     */
    void deleteIndexModel(List<Long> ids);

    /**
     * 获得索引模型分页
     *
     * @param pageReqVO 分页查询
     * @return 索引模型分页
     */
    PageResult<SearchIndexModelDO> getIndexModelPage(SearchIndexModelPageReqVO pageReqVO);

}