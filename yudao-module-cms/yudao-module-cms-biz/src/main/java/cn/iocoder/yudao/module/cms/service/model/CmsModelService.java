package cn.iocoder.yudao.module.cms.service.model;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dto.MetaModel;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 内容模型 Service 接口
 *
 * @author Lilia
 */
public interface CmsModelService {

    MetaModel getMetaModel(Long modelId);

    /**
     * 创建内容模型
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createModel(@Valid CmsModelSaveReqVO createReqVO, Long siteId);
    void createModel(CmsModelDO createReqVO);
    /**
     * 更新内容模型
     *
     * @param updateReqVO 更新信息
     */
    void updateModel(@Valid CmsModelSaveReqVO updateReqVO);
    void updateModel(CmsModelDO updateReqVO);

    /**
     * 删除内容模型
     *
     * @param id 编号
     */
    void deleteModel(Long id);

    /**
     * 获得内容模型
     *
     * @param id 编号
     * @return 内容模型
     */
    CmsModelDO getModel(Long id);
    CmsModelRespVO getCmsModel(Long id);

    /**
     * 获得内容模型分页
     *
     * @param pageReqVO 分页查询
     * @return 内容模型分页
     */
    PageResult<CmsModelDO> getModelPage(CmsModelPageReqVO pageReqVO);

    // ==================== 子表（内容模型字段） ====================

    /**
     * 获得内容模型字段列表
     *
     * @param modelId 所属模型ID
     * @return 内容模型字段列表
     */
    List<CmsModelFieldDO> getModelFieldListByModelId(Long modelId);

    /**
     * 获得内容模型数据表名
     *
     * @param type 类型
     * @return 内容模型数据表列表
     */
    List<String> listModelDataTables(String type);
    /**
     * 模型数据表字段
     */
    List<String> listModelTableFields(CmsModelRespVO model);

    List<CmsModelDO> getModelOptions(CmsModelPageReqVO pageReqVO);

    List<CmsModelDataRespVO> getModelData(Long modelId, String dataType, Long dataId);

    List<CmsModelDO> selectListInModelIds(Set<String> modelIdStrings);

    Long selectCountByCode(String code);

    void clearCache(Long id);
}