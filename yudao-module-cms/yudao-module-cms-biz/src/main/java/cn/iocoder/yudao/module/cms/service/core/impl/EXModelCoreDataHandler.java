package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsExtendModelData;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsExtendModelDataMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.ModelDataType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.model.CmsModelFieldService;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_CmsImage;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_CmsResource;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_Editor;
import cn.iocoder.yudao.module.cms.service.property.impl.CatalogExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description 扩展模型内容核心数据处理器
 * @date 2025/3/14 16:39
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class EXModelCoreDataHandler implements ICoreDataHandler {

    private static final String XMODEL_TABLE_SUFFIX = "_cms_exmodel";

    private final CmsExtendModelDataMapper modelDataMapper;

    private final CmsModelService modelService;

    private final CmsModelFieldService modelFieldService;

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出扩展模型数据");
        // 扩展模型数据导出
        Set<String> modelIdStrings = new HashSet<>();
        String siteModelIdStr = SiteExtendModelProperty.getValue(context.getSite().getConfigProps());
        modelIdStrings.add(siteModelIdStr);

        List<CmsColumnDO> catalogs = catalogService.selectListBySiteId(context.getSite().getId());
        catalogs.forEach(catalog -> {
            String catalogModelIdStr = CatalogExtendModelProperty.getValue(catalog.getConfigProps());
            modelIdStrings.add(catalogModelIdStr);
            String contentModelIdStr = ContentExtendModelProperty.getValue(catalog.getConfigProps());
            modelIdStrings.add(contentModelIdStr);
        });

        // 扩展模型
        List<CmsModelDO> modelList = this.modelService.selectListInModelIds(modelIdStrings);
        context.saveData(CmsModelDO.TABLE_NAME + XMODEL_TABLE_SUFFIX, JsonUtils.toJsonString(modelList));
        // 扩展模型字段
        List<CmsModelFieldDO> fieldList = this.modelFieldService.selectListInModelIds(modelIdStrings);
        context.saveData(CmsModelFieldDO.TABLE_NAME + XMODEL_TABLE_SUFFIX, JsonUtils.toJsonString(fieldList));
        // 扩展模型数据
        int pageSize = 200;
        int fileIndex = 1;
        for (CmsModelDO model : modelList) {
            int pageIndex = 1;
            while (true) {
                LambdaQueryWrapper<CmsExtendModelData> q = new LambdaQueryWrapper<CmsExtendModelData>()
                        .eq(CmsExtendModelData::getModelId, model.getId());
                Page<CmsExtendModelData> page = modelDataMapper.selectPage(new Page<>(pageIndex, pageSize, false), q);
                if (page.getRecords().isEmpty()) {
                    break;
                }
                pageIndex++;
                context.saveData(CmsExtendModelData.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                fileIndex++;
            }
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入扩展模型");
        // XModel
        Map<Long, Long> modelIdMapping = new HashMap<>();
        List<File> files = context.readDataFiles(CmsModelDO.TABLE_NAME + XMODEL_TABLE_SUFFIX);
        files.forEach(f -> {
            List<CmsModelDO> list = JsonUtils.parseArray(f, CmsModelDO.class);
            for (CmsModelDO data : list) {
                Long oldModelId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    Long count = modelService.selectCountByCode(data.getCode());
                    if (count > 0) {
                        data.setCode(context.getSite().getPath() + "_" + data.getCode());
                    }
                    data.setOwnerId(context.getSite().getId().toString());
                    data.setCreator(context.getOperator());
                    modelService.createModel(data);
                    modelIdMapping.put(oldModelId, data.getId());
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入扩展模型`" + oldModelId + "`失败：" + e.getMessage());
                    log.error("Import xmodel failed: {}", data.getCode(), e);
                }
            }
        });
        // XModelField
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入扩展模型字段");
        files = context.readDataFiles(CmsModelFieldDO.TABLE_NAME + XMODEL_TABLE_SUFFIX);
        files.forEach(f -> {
            List<CmsModelFieldDO> list = JsonUtils.parseArray(f, CmsModelFieldDO.class);
            for (CmsModelFieldDO data : list) {
                Long oldFieldId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setModelId(modelIdMapping.get(data.getModelId()));
                    data.setCreator(context.getOperator());
                    modelFieldService.createModelField(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入扩展模型字段`" + oldFieldId + "`失败：" + e.getMessage());
                    log.error("Import xmodel field failed: {}", data.getCode(), e);
                }
            }
        });
        // CmsExtendModelData
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入扩展模型数据");
        files = context.readDataFiles(CmsExtendModelData.TABLE_NAME);
        files.forEach(f -> {
            List<CmsExtendModelData> list = JsonUtils.parseArray(f, CmsExtendModelData.class);
            for (CmsExtendModelData data : list) {
                String oldKey = data.getModelId() + "-" + data.getDataType() + "-" + data.getDataId();
                try {
                    Long dataId = switch (data.getDataType()) {
                        case ModelDataType.SITE -> context.getSite().getId();
                        case ModelDataType.CATALOG -> context.getCatalogIdMap().get(data.getDataId());
                        case ModelDataType.CONTENT -> context.getContentIdMap().get(data.getDataId());
                        default -> null;
                    };
                    if (Objects.isNull(dataId)) {
                        throw new RuntimeException("Old `data_id` linked data is missing.");
                    }
                    data.setDataId(dataId);
                    data.setModelId(modelIdMapping.get(data.getModelId()));
                    // 处理图片和富文本内部链接
                    MetaModel model = modelService.getMetaModel(data.getModelId());
                    model.getFields().forEach(field -> {
                        if (MetaControlType_CmsImage.TYPE.equals(field.getControlType())
                                || MetaControlType_CmsResource.TYPE.equals(field.getControlType())) {
                            String fieldValue = data.getStringFieldValue(field.getFieldName());
                            if (StringUtils.isNotBlank(fieldValue)) {
                                List<MetaControlType_CmsResource.CmsResourceMetaValue> resources = JsonUtils.parseArray(fieldValue, MetaControlType_CmsResource.CmsResourceMetaValue.class);
                                if (Objects.nonNull(resources)) {
                                    resources.forEach(resource -> {
                                        String iurl = context.dealInternalUrl(resource.getPath());
                                        resource.setPath(iurl);
                                    });
                                    data.setFieldValue(field.getFieldName(), JsonUtils.toJsonString(resources));
                                }
                            }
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
                    modelDataMapper.insert(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入扩展模型数据`" + oldKey + "`失败：" + e.getMessage());
                    log.error("Import xmodel data failed: {}", oldKey, e);
                }
            }
        });
        // 更新站点及栏目扩展模型配置
        try {
            Long siteModelId = NumberUtils.toLong(SiteExtendModelProperty.getValue(context.getSite().getConfigProps()));
            if (IdUtils.validate(siteModelId) && modelIdMapping.containsKey(siteModelId)) {
                context.getSite().getConfigProps().put(SiteExtendModelProperty.ID,
                        modelIdMapping.get(siteModelId).toString());
                siteService.updateById(context.getSite());
                siteService.clearCache(context.getSite().getId());
            }
            List<CmsColumnDO> catalogs = catalogService.selectListBySiteId(context.getSite().getId());
            catalogs.forEach(catalog -> {
                boolean changed = false;
                Long catalogModelId = NumberUtils.toLong(CatalogExtendModelProperty.getValue(catalog.getConfigProps()));
                if (IdUtils.validate(catalogModelId) && modelIdMapping.containsKey(catalogModelId)) {
                    catalog.getConfigProps().put(CatalogExtendModelProperty.ID,
                            modelIdMapping.get(catalogModelId).toString());
                    changed = true;
                }
                Long contentModelId = NumberUtils.toLong(ContentExtendModelProperty.getValue(catalog.getConfigProps()));
                if (IdUtils.validate(contentModelId) && modelIdMapping.containsKey(contentModelId)) {
                    catalog.getConfigProps().put(ContentExtendModelProperty.ID,
                            modelIdMapping.get(contentModelId).toString());
                    changed = true;
                }
                if (changed) {
                    catalogService.updateColumnManager(catalog);
                    catalogService.clearCache(catalog);
                }
            });
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("更新站点及栏目扩展模型配置失败");
            log.error("Import site/catalog exmodel config failed: {}", context.getSite().getId(), e);
        }
    }
}
