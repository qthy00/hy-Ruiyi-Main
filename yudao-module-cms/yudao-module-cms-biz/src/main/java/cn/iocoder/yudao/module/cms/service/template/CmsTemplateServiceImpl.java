package cn.iocoder.yudao.module.cms.service.template;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.template.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.template.CmsTemplateMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 模板管理 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsTemplateServiceImpl implements CmsTemplateService {

    @Resource
    private CmsTemplateMapper templateMapper;

    @Override
    public Long createTemplate(CmsTemplateSaveReqVO createReqVO) {
        // 插入
        CmsTemplateDO template = BeanUtils.toBean(createReqVO, CmsTemplateDO.class);
        templateMapper.insert(template);
        // 返回
        return template.getId();
    }

    @Override
    public void updateTemplate(CmsTemplateSaveReqVO updateReqVO) {
        // 校验存在
        validateTemplateExists(updateReqVO.getId());
        // 更新
        CmsTemplateDO updateObj = BeanUtils.toBean(updateReqVO, CmsTemplateDO.class);
        templateMapper.updateById(updateObj);
    }

    @Override
    public void deleteTemplate(Long id) {
        // 校验存在
        validateTemplateExists(id);
        // 删除
        templateMapper.deleteById(id);
    }

    private void validateTemplateExists(Long id) {
        if (templateMapper.selectById(id) == null) {
            throw exception(TEMPLATE_NOT_EXISTS);
        }
    }

    @Override
    public CmsTemplateDO getTemplate(Long id) {
        return templateMapper.selectById(id);
    }

    @Override
    public PageResult<CmsTemplateDO> getTemplatePage(CmsTemplatePageReqVO pageReqVO) {
        return templateMapper.selectPage(pageReqVO);
    }

}