package cn.iocoder.yudao.module.cms.service.customForm;

import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.module.cms.service.customForm.rule.ICustomFormLimitRule;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 自定义表单 Service 接口
 *
 * @author Lilia
 */
public interface CmsCustomFormService {

    /**
     * 创建自定义表单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomForm(@Valid CmsCustomFormSaveReqVO createReqVO);
    void createCustomForm(CmsCustomFormDO createReqVO);
    /**
     * 更新自定义表单
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomForm(@Valid CmsCustomFormSaveReqVO updateReqVO);

    /**
     * 删除自定义表单
     *
     * @param ids 编号
     */
    void deleteCustomForm(List<Long> ids);

    /**
     * 获得自定义表单
     *
     * @param id 编号
     * @return 自定义表单
     */
    CmsCustomFormDO getCustomForm(Long id);

    /**
     * 获得自定义表单分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义表单分页
     */
    PageResult<CmsCustomFormDO> getCustomFormPage(CmsCustomFormPageReqVO pageReqVO);
    /**
     * 发布自定义表单
     *
     * @param ids 编号
     */
    void publishCustomForms(@Valid List<Long> ids);
    /**
     * 下线自定义表单
     *
     * @param ids 编号
     */
    void offlineCustomForms(@Valid List<Long> ids) throws IOException;

    List<CmsCustomFormDO> getCustomFormListBySiteId(Long siteId);

    ICustomFormLimitRule getLimitRule(String ruleId);
}