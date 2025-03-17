package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.module.cms.dal.dto.FieldOptions;
import cn.iocoder.yudao.module.cms.dal.dto.MetaModelField;
import cn.iocoder.yudao.module.cms.service.config.CmsDataTableService;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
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
     * Model 内存缓存，提升访问速度
     */
    private static Map<Long, CmsDataTableDO> models;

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

    /**
     * 私有构造方法，避免外部直接实例化
     */
    public static ModelUtils getInstance()  {
        // 在第一次获取实例时进行初始化
        if (models == null) {
            long now = System.currentTimeMillis();
            models = new HashMap<>();
            // 进行其他初始化逻辑
            CmsDataTableService cmsDataTableService = SpringUtils.getBean(CmsDataTableService.class);
            List<CmsDataTableDO> list = cmsDataTableService.getTableList();
            for (CmsDataTableDO model : list) {
                // 缓存
                models.put(model.getId(), model);
            }
            log.info("初始化 ModelUtils 完成，耗时：{} ms", System.currentTimeMillis() - now);
        }
        return Holder.INSTANCE;
    }


    /**
     * 静态内部类用于持有 Singleton 实例
     */
    private static class Holder {
        private static final ModelUtils INSTANCE = new ModelUtils();
    }


    /**
     * 获得指定ID对应的 Model
     *
     * @param id 数据表编号
     * @return Model
     */
    public static CmsDataTableDO getModel(Long id) {
        return models.get(id);
    }

    /**
     * 获得指定Model对应的 tableName
     *
     * @param name  数据表标识
     * @return Model ID
     */
    public static String getModelTableName(String name) {
        for (CmsDataTableDO model : models.values()) {
            if (model.getName().equals(name)) {
                return model.getTableName();
            }
        }
        return null;
    }

    /**
     * 获得所有的 Model中的name
     *
     * @return 全部模型名
     */
    public static List<String> getModelNames() {
        List<String> names = new ArrayList<>();
        models.forEach((k, v) -> names.add(v.getName()));
        return names;
    }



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
                return dictDataApi.getDictDataList(options.getValue())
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
