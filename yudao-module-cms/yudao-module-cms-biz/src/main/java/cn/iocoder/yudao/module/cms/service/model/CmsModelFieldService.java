package cn.iocoder.yudao.module.cms.service.model;

import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;
import java.util.Set;

/**
 * 内容模型字段 Service 接口
 *
 * @author Lilia
 */
public interface CmsModelFieldService {

    /**
     * 创建内容模型字段
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createModelField(@Valid CmsModelFieldSaveReqVO createReqVO);
    void createModelField(CmsModelFieldDO createReqVO);
    /**
     * 更新内容模型字段
     *
     * @param updateReqVO 更新信息
     */
    void updateModelField(@Valid CmsModelFieldSaveReqVO updateReqVO);

    /**
     * 删除内容模型字段
     *
     * @param id 编号
     */
    void deleteModelField(Long id);

    /**
     * 获得内容模型字段
     *
     * @param id 编号
     * @return 内容模型字段
     */
    CmsModelFieldDO getModelField(Long id);

    /**
     * 获得内容模型字段分页
     *
     * @param pageReqVO 分页查询
     * @return 内容模型字段分页
     */
    PageResult<CmsModelFieldDO> getModelFieldPage(CmsModelFieldPageReqVO pageReqVO);

    List<CmsModelFieldDO> selectListInModelIds(Set<String> modelIdStrings);

    List<CmsModelFieldDO> selectListByModelId(Long modelId);
}