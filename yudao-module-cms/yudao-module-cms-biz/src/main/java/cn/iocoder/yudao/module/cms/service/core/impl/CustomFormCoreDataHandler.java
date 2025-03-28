package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormData;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.dal.mysql.customForm.CmsCustomFormDataMapper;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormService;
import cn.iocoder.yudao.module.cms.service.model.CmsModelFieldService;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_CmsImage;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_Editor;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/25 05:43
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomFormCoreDataHandler implements ICoreDataHandler {

    private static final String MODEL_TABLE_SUFFIX = "_cms_custom_form";

    private final CmsCustomFormService customFormService;

    private final CmsCustomFormDataMapper customFormDataMapper;

    private final CmsModelService modelService;

    private final CmsModelFieldService modelFieldService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出自定义表单数据");
        // 自定义表单数据导出
        List<CmsCustomFormDO> customForms = customFormService.getCustomFormListBySiteId(context.getSite().getId());

        context.saveData(CmsCustomFormDO.TABLE_NAME, JsonUtils.toJsonString(customForms));

        // 自定义表单关联扩展模型
        List<Long> modelIds = customForms.stream().map(CmsCustomFormDO::getModelId).toList();
        if (modelIds.isEmpty()) {
            return;
        }
        Set<String> modelIdStrings = new HashSet<>();
        modelIds.forEach(modelId -> modelIdStrings.add(modelId.toString()));
        List<CmsModelDO> modelList = this.modelService.selectListInModelIds(modelIdStrings);
        context.saveData(CmsModelDO.TABLE_NAME + MODEL_TABLE_SUFFIX, JsonUtils.toJsonString(modelList));
        // 扩展模型字段
        List<CmsModelFieldDO> fieldList = this.modelFieldService.selectListInModelIds(modelIdStrings);
        context.saveData(CmsModelFieldDO.TABLE_NAME + MODEL_TABLE_SUFFIX, JsonUtils.toJsonString(fieldList));
        // 扩展模型数据
        int pageSize = 200;
        int fileIndex = 1;
        for (CmsModelDO model : modelList) {
            int pageIndex = 1;
            while (true) {
                LambdaQueryWrapper<CmsCustomFormData> q = new LambdaQueryWrapper<CmsCustomFormData>()
                        .eq(CmsCustomFormData::getModelId, model.getId());
                Page<CmsCustomFormData> page = customFormDataMapper.selectPage(new Page<>(pageIndex, pageSize, false), q);
                if (page.getRecords().isEmpty()) {
                    break;
                }
                pageIndex++;
                context.saveData(CmsCustomFormData.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                fileIndex++;
            }
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        // CmsCustomForm
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入自定义表单");
        Map<Long, Long> customFormIdMapping = new HashMap<>();
        List<File> files = context.readDataFiles(CmsCustomFormDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsCustomFormDO> list = JsonUtils.parseArray(f, CmsCustomFormDO.class);
            for (CmsCustomFormDO data : list) {
                Long oldFormId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setModelId(data.getId());
                    data.setSiteId(context.getSite().getId());
                    customFormService.createCustomForm(data);
                    customFormIdMapping.put(oldFormId, data.getId());
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入自定义表单`" + oldFormId + "`失败：" + e.getMessage());
                    log.error("Import custom form failed: {}", data.getCode(), e);
                }
            }
        });
        if (files.isEmpty()) {
            return;
        }
        // CmsModelDO
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入自定义表单元数据模型");
        files = context.readDataFiles(CmsModelDO.TABLE_NAME + MODEL_TABLE_SUFFIX);
        files.forEach(f -> {
            List<CmsModelDO> list = JsonUtils.parseArray(f, CmsModelDO.class);
            for (CmsModelDO data : list) {
                Long oldModelId = data.getId();
                try {
                    data.setId(customFormIdMapping.get(data.getId()));
                    data.setCode(data.getId().toString());
                    data.setOwnerId(context.getSite().getId().toString());
                    modelService.createModel(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入自定义表单元数据模型`" + oldModelId + "`失败：" + e.getMessage());
                    log.error("Import custom form CmsModelDO failed: {}", data.getCode(), e);
                }
            }
        });
        // CmsModelFieldDO
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入自定义表单模型字段");
        files = context.readDataFiles(CmsModelFieldDO.TABLE_NAME + MODEL_TABLE_SUFFIX);
        files.forEach(f -> {
            List<CmsModelFieldDO> list = JsonUtils.parseArray(f, CmsModelFieldDO.class);
            for (CmsModelFieldDO data : list) {
                Long oldFieldId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setModelId(customFormIdMapping.get(data.getModelId()));
                    modelFieldService.createModelField(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入自定义表单模型字段`" + oldFieldId + "`失败：" + e.getMessage());
                    log.error("Import custom form CmsModelFieldDO field failed: {}", data.getCode(), e);
                }
            }
        });
        // CmsCustomFormData
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入自定义表单数据");
        files = context.readDataFiles(CmsCustomFormData.TABLE_NAME);
        files.forEach(f -> {
            List<CmsCustomFormData> list = JsonUtils.parseArray(f, CmsCustomFormData.class);
            for (CmsCustomFormData data : list) {
                String oldKey = data.getModelId() + "-" + data.getDataId();
                try {
                    data.setDataId(IdUtils.getSnowflakeId());
                    data.setModelId(customFormIdMapping.get(data.getModelId()));
                    // 处理图片和富文本内部链接
                    MetaModel model = modelService.getMetaModel(data.getModelId());
                    model.getFields().forEach(field -> {
                        if (MetaControlType_CmsImage.TYPE.equals(field.getControlType())) {
                            String fieldValue = data.getStringFieldValue(field.getFieldName());
                            data.setFieldValue(field.getFieldName(), context.dealInternalUrl(fieldValue));
                        } else if (MetaControlType_Editor.TYPE.equals(field.getControlType())) {
                            String fieldValue = data.getStringFieldValue(field.getFieldName());
                            if (StrUtils.isNotEmpty(fieldValue)) {
                                // 替换正文内部资源地址
                                StringBuilder html = new StringBuilder();
                                int index = 0;
                                Matcher matcher = InternalUrlUtils.InternalUrlTagPattern.matcher(fieldValue);
                                while (matcher.find()) {
                                    String tagStr = matcher.group();
                                    String iurl = matcher.group(1);
                                    String newIurl = context.dealInternalUrl(iurl);
                                    tagStr = StrUtils.replaceEx(tagStr, iurl, newIurl);
                                    html.append(fieldValue, index, matcher.start()).append(tagStr);
                                    index = matcher.end();
                                }
                                html.append(fieldValue.substring(index));
                                data.setFieldValue(field.getFieldName(), html.toString());
                            }
                        }
                    });
                    customFormDataMapper.insert(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入自定义及表单数据`" + oldKey + "`失败：" + e.getMessage());
                    log.error("Import custom form data failed: {} - {}", data.getModelId(), data.getDataId(), e);
                }
            }
        });
    }
}
