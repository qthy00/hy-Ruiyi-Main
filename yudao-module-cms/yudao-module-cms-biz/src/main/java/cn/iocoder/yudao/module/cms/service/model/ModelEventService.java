package cn.iocoder.yudao.module.cms.service.model;

import cn.hutool.core.util.NumberUtil;
import cn.iocoder.yudao.module.cms.fixed.ModelDataType;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.service.model.impl.CmsExtendMetaModelType;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteExtendModelProperty;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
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
}
