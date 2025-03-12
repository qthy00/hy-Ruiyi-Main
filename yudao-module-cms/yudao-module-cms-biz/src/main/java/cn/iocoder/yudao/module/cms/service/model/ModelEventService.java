package cn.iocoder.yudao.module.cms.service.model;

import cn.hutool.core.util.NumberUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.fixed.ModelDataType;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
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
        MqContentDTO content = message.getContent();
        String modelId = ContentExtendModelProperty.getValue(message.getCatalog().getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = String.valueOf(content.getId());
            this.saveModelData(Long.valueOf(modelId), ModelDataType.CONTENT, dataId, message.getParams());
        }
    }

    public void afterContentDelete(ContentSendMessage message) {
        MqContentDTO content = message.getContent();
        String modelId = ContentExtendModelProperty.getValue(message.getCatalog().getConfigProps());
        if (NumberUtils.isDigits(modelId)) {
            String dataId = String.valueOf(content.getId());
            this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
                    List.of(Map.of(
                            CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                            CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CONTENT,
                            CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                    )));
        }
    }

    public void afterContentCopy(ContentSendMessage message) {
        MqContentDTO sourceContent = message.getContent();
        CmsColumnDO sourceCatalog = catalogService.getCatalog(sourceContent.getCatalogId());
        String sourceModelId = ContentExtendModelProperty.getValue(sourceCatalog.getConfigProps());

        MqContentDTO copyContent = message.getCopyContent();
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
