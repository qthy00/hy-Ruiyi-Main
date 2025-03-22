package cn.iocoder.yudao.module.cms.service.model;

import cn.hutool.core.util.NumberUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.ModelDataType;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.model.impl.CmsExtendMetaModelType;
import cn.iocoder.yudao.module.cms.service.property.impl.CatalogExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteExtendModelProperty;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author Lilia
 * @Description 模型数据服务类
 * @date 2025/2/25 12:31
 **/
@Service
public class ModelEventService {

    @Resource
    private IModelDataService modelDataService;

    @Resource
    private CmsColumnService catalogService;


    public void afterSiteSave(SiteSendMessage message) {
        String modelId = SiteExtendModelProperty.getValue(message.getConfigProps());
        if(NumberUtil.isInteger(modelId)){
            String dataId = message.getSiteId().toString();
            saveModelData(Long.valueOf(modelId), ModelDataType.SITE, dataId, message.getParams());
        }
    }

    public void afterSiteDelete(CmsSiteDO site) {
        String modelId = SiteExtendModelProperty.getValue(site.getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = site.getId().toString();
            this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
                    List.of(Map.of(
                            CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                            CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.SITE,
                            CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                    )));
        }
    }


    private void saveModelData(Long modelId, String dataType, String dataId, Map<String, Object> params) {
        Map<String, Object> dataMap = new HashMap<>();
        params.forEach((fieldCode, value) -> {
            if (fieldCode.startsWith(CmsExtendMetaModelType.DATA_FIELD_PREFIX)) {
                fieldCode = StringUtils.substringAfter(fieldCode, CmsExtendMetaModelType.DATA_FIELD_PREFIX);
            }
            dataMap.put(fieldCode, value);
        });
        dataMap.put(CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId);
        dataMap.put(CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), dataType);
        dataMap.put(CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId);
        modelDataService.saveModelData(modelId, dataMap);
    }

    public void afterCatalogSave(CatalogSendMessage message) {
        String modelId = CatalogExtendModelProperty.getValue(message.getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = message.getCatalogId().toString();
            this.saveModelData(Long.valueOf(modelId), ModelDataType.CATALOG, dataId, message.getParams());
        }
    }

    public void afterContentSave(ContentSendMessage message) {
        IContent<?> content = message.getContent();
        String modelId = ContentExtendModelProperty.getValue(content.getCatalog().getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = String.valueOf(content.getContentEntity().getId());
            this.saveModelData(Long.valueOf(modelId), ModelDataType.CONTENT, dataId, message.getParams());
        }
    }

    public void afterContentDelete(ContentSendMessage message) {
        IContent<?> content = message.getContent();
        String modelId = ContentExtendModelProperty.getValue(message.getCatalog().getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = String.valueOf(content.getContentEntity().getId());
            this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
                    List.of(Map.of(
                            CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                            CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CONTENT,
                            CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                    )));
        }
    }

    public void afterContentCopy(ContentSendMessage message) {
        CmsContentDO sourceContent = message.getOldContent();
        CmsColumnDO sourceCatalog = catalogService.getCatalog(sourceContent.getCatalogId());
        String sourceModelId = ContentExtendModelProperty.getValue(sourceCatalog.getConfigProps());

        CmsContentDO copyContent = message.getCopyContent();
        CmsColumnDO copyCatalog = catalogService.getCatalog(copyContent.getCatalogId());
        String copyModelId = ContentExtendModelProperty.getValue(copyCatalog.getConfigProps());

        if (NumberUtils.isDigits(sourceModelId) && IdUtils.validate(Long.valueOf(sourceModelId))
                && sourceModelId.equals(copyModelId)) {
            Map<String, Object> data = this.modelDataService.getModelDataByPkValue(Long.valueOf(sourceModelId), Map.of(
                    CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), sourceModelId,
                    CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CONTENT,
                    CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), sourceContent.getId()
            ));
            if (!data.isEmpty()) {
                this.saveModelData(Long.valueOf(sourceModelId), ModelDataType.CONTENT, copyContent.getId().toString(), data);
            }
        }
    }

    public void removeModelDataByCatalog(CatalogSendMessage message) {
        String modelId = CatalogExtendModelProperty.getValue(message.getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = message.getCatalogId().toString();
            this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
                    List.of(Map.of(
                            CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                            CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CATALOG,
                            CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                    )));
        }
    }

    public void afterContentEditorInit(ContentVO content) {
        CmsColumnDO catalog = this.catalogService.getCatalog(content.getCatalogId());
        String modelId = ContentExtendModelProperty.getValue(catalog.getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            content.getCatalogConfigProps().put(ContentExtendModelProperty.ID, modelId);
        }
    }


}
