package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.FieldOptions;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getCurrentSite;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MODEL_UNSUPPORTED_META_TYPE;

/**
 * @author Lilia
 * @Description 模型工具类
 * @date 2024/4/25 18:44
 **/
@Slf4j
@Component
public class ModelUtils {


    /**
     * 字段选择项类型：文本
     * <p>格式：</p>
     */
    public final static String OPTIONS_TYPE_TEXT = "text";

    /**
     * 字段选择项类型：字典数据
     */
    public final static String OPTIONS_TYPE_DICT = "dict";

    private static final Map<String, IMetaModelType> metaModelTypeMap = SpringUtils.getBeansOfType(IMetaModelType.class);

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);



    public static IMetaModelType getMetaModelType(String type) {
        IMetaModelType iMetaModelType = metaModelTypeMap.get(IMetaModelType.BEAN_PREFIX + type);
        if(Objects.isNull(iMetaModelType)) {
            throw exception(MODEL_UNSUPPORTED_META_TYPE, type);
        }
        return iMetaModelType;
    }

    public static void validateMetaModelTypes() {
        for (IMetaModelType mmt : metaModelTypeMap.values()) {
            Optional<MetaModelField> opt = mmt.getFixedFields().stream()
                    .filter(f -> f.getFieldName().equals(IMetaModelType.MODEL_ID_FIELD_NAME))
                    .findFirst();
            Assert.isTrue(opt.isPresent(), () -> new RuntimeException("IMetaModelType[" + mmt.getType() + "] missing mandatory field `model_id`."));
        }
    }

    public static List<Map<String, String>> getOptions(FieldOptions options) {
        List<Map<String, String>> list = new ArrayList<>();
        if (options != null && StringUtils.isNotEmpty(options.getValue())) {
            if (ModelUtils.OPTIONS_TYPE_DICT.equals(options.getType())) {
                return dictDataApi.getDictDataList(options.getValue(), DictModuleEnum.CMS, getCurrentSite())
                        .stream().map(dd -> Map.of("value", dd.getValue(), "name", dd.getLabel()))
                        .toList();
            } else if(ModelUtils.OPTIONS_TYPE_TEXT.equals(options.getType())) {
                String[] split = options.getValue().split("\n");
                for (String string : split) {
                    if (string.contains("=")) {
                        String value = StringUtils.substringBefore(string, "=");
                        String name = StringUtils.substringAfter(string, "=");
                        list.add(Map.of("value", value, "name", name));
                    }
                }
            }
        }
        return list;
    }



}
