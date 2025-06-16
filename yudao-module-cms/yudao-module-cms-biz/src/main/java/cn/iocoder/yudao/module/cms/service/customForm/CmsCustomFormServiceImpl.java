package cn.iocoder.yudao.module.cms.service.customForm;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.CustomFormConsts;
import cn.iocoder.yudao.module.cms.fixed.dict.CustomFormStatus;
import cn.iocoder.yudao.module.cms.service.customForm.rule.ICustomFormLimitRule;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_CustomFormTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.SiteTemplateType;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.customForm.CmsCustomFormMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 自定义表单 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsCustomFormServiceImpl implements CmsCustomFormService {

    
    private final CmsCustomFormMapper customFormMapper;

    private final CmsModelService modelService;

    private final CmsSiteService siteService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;

    private final Map<String, ICustomFormLimitRule> limitRuleMap;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCustomForm(CmsCustomFormSaveReqVO createReqVO) {
        // 插入
        CmsCustomFormDO customForm = BeanUtils.toBean(createReqVO, CmsCustomFormDO.class);
        customForm.setId(IdUtils.getSnowflakeId());
        customForm.setModelId(customForm.getId());
        customForm.setStatus(CustomFormStatus.DRAFT);
        customFormMapper.insert(customForm);
        // 创建关联元数据模型
        CmsModelDO model = new CmsModelDO();
        model.setId(customForm.getId());
        model.setName(customForm.getName());
        model.setCode(customForm.getId().toString());
        model.setTableName(createReqVO.getTableName());
        model.setOwnerType(CmsCustomFormMetaModelType.TYPE);
        modelService.createModel(model);
        // 返回
        return customForm.getId();
    }

    @Override
    public void createCustomForm(CmsCustomFormDO createReqVO) {
        customFormMapper.insert(createReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomForm(CmsCustomFormSaveReqVO updateReqVO) {
        // 校验存在
        CmsCustomFormDO form = getCustomForm(updateReqVO.getId());
        if(!updateReqVO.getName().equals(form.getName())){
            CmsModelDO model = modelService.getModel(form.getModelId());
            model.setName(updateReqVO.getName());
            modelService.updateModel(model);
            modelService.clearCache(model.getId());
        }
        // 更新
        BeanUtils.copyProperties(updateReqVO, form, "templates");
        form.setTemplates(form.getTemplates());
        updateReqVO.getTemplates().forEach(item -> form.getTemplates().put(item.get("code"), item.get("template")));
        customFormMapper.updateById(form);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomForm(List<Long> ids) {
        // 删除
        customFormMapper.deleteByIds(ids);
        for (Long id : ids){
            modelService.deleteModel(id);
        }
    }


    @Override
    public CmsCustomFormDO getCustomForm(Long id) {
        CmsCustomFormDO formDO = customFormMapper.selectById(id);
        if (formDO == null) {
            throw exception(CUSTOM_FORM_NOT_EXISTS);
        }
        return formDO;
    }

    @Override
    public PageResult<CmsCustomFormDO> getCustomFormPage(CmsCustomFormPageReqVO pageReqVO) {
        return customFormMapper.selectPage(pageReqVO);
    }

    @Override
    public void publishCustomForms(List<Long> ids) {
        // 更改状态
        List<CmsCustomFormDO> forms = customFormMapper.selectList(CmsCustomFormDO::getId, ids);
        if (forms.isEmpty()) {
            return;
        }
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(forms.get(0).getSiteId());
        for (CmsCustomFormDO form : forms) {
            if (form.getStatus() != CustomFormStatus.PUBLISHED) {
                form.setStatus(CustomFormStatus.PUBLISHED);
                this.customFormMapper.updateById(form);
            }
            // 生成静态页面
            publishPipes.forEach(pp -> this.customFormStaticize(form, pp.getCode()));
        }
    }

    @Override
    public void offlineCustomForms(List<Long> ids) throws IOException {
        List<CmsCustomFormDO> forms = customFormMapper.selectList(CmsCustomFormDO::getId, ids);
        if (forms.isEmpty()) {
            return;
        }
        CmsSiteDO site = this.siteService.getSite(forms.get(0).getSiteId());
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(site.getId());
        for (CmsCustomFormDO form : forms) {
            if (form.getStatus() != CustomFormStatus.OFFLINE) {
                form.setStatus(CustomFormStatus.OFFLINE);
                this.customFormMapper.updateById(form);
            }
            // 删除静态文件
            for (CmsPublishPipeDO pp : publishPipes) {
                String siteRoot = SiteUtils.getSiteRoot(site, pp.getCode());
                File f = new File(siteRoot + CustomFormConsts.STATICIZE_DIRECTORY
                        + form.getCode() + "." + site.getStaticSuffix(pp.getCode()));
                if (f.exists()) {
                    FileUtils.delete(f);
                }
            }
        }
    }

    @Override
    public List<CmsCustomFormDO> getCustomFormListBySiteId(Long siteId) {
        return customFormMapper.selectList(CmsCustomFormDO::getSiteId, siteId);
    }

    @Override
    public ICustomFormLimitRule getLimitRule(String ruleId) {
        return this.limitRuleMap.get(ICustomFormLimitRule.BEAN_PREFIX + ruleId);
    }

    private void customFormStaticize(CmsCustomFormDO form, String publishPipeCode) {
        CmsSiteDO site = this.siteService.getSite(form.getSiteId());

        String template = form.getTemplates().get(publishPipeCode);
        if (StrUtils.isEmpty(template)) {
            template = PublishPipeProp_CustomFormTemplate.getValue(publishPipeCode, site.getPublishPipeProps());
        }
        if (StrUtils.isEmpty(template)) {
            log.warn("[{}]自定义表单[{}]模板未设置或文件不存在", publishPipeCode, form.getName());
            return; // 未设置模板不生成静态文件
        }
        try {
            // 模板上下文
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, template);
            TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to data mode
            ITemplateType templateType = this.templateService.getTemplateType(SiteTemplateType.TypeId);
            templateType.initTemplateData(form.getSiteId(), templateContext,null);
            templateContext.getVariables().put(CustomFormConsts.TemplateVariable_CustomForm,
                    CustomFormConsts.getCustomFormVariables(form, site, publishPipeCode));
            // 静态化文件地址
            String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
            templateContext.setDirectory(siteRoot + CustomFormConsts.STATICIZE_DIRECTORY);
            String fileName = form.getCode() + "." + site.getStaticSuffix(publishPipeCode);
            templateContext.setFirstFileName(fileName);
            // 静态化
            this.staticizeService.process(templateContext);
        } catch (TemplateException | IOException e) {
            log.warn(AsyncTaskManager.addErrMessage(StrUtils.messageFormat("[{0}]自定义表单模板解析失败：{1}",
                    publishPipeCode, form.getName())));
        }
    }
}