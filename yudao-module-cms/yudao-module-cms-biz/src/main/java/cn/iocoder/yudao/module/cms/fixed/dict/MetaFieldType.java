package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.BaseModelData;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getCurrentSite;

/**
 * @author Lilia
 * @Description 元数据字段类型
 * @date 2025/2/22 23:36
 **/
@Component(FixedDictType.BEAN_PREFIX + MetaFieldType.TYPE)
public class MetaFieldType extends FixedDictType {

    public static final String TYPE = "cms_meta_field_type";

    public static final String SHORT_TEXT = "short_text";

    public static final String MEDIUM_TEXT = "medium_text";

    public static final String LARGE_TEXT = "large_text";

    public static final String CLOB_TEXT = "clob_text";

    public static final String LONG = "long";

    public static final String DOUBLE = "double";

    public static final String DATETIME = "datetime";

    private static final String[] STRING_FIELD = { SHORT_TEXT, MEDIUM_TEXT, LARGE_TEXT, CLOB_TEXT };

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    /**
     * 字典项备注=可用字段数量
     *
     * @see BaseModelData
     */
    public MetaFieldType() {
        super(TYPE, "元数据字段类型");
        super.addDictData("VARCHAR(50)", SHORT_TEXT, 1, "25");
        super.addDictData("VARCHAR(200)", MEDIUM_TEXT, 2, "25");
        super.addDictData("VARCHAR(2000)", LARGE_TEXT, 3, "4");
        super.addDictData("MEDIUMTEXT", CLOB_TEXT, 4, "1");
        super.addDictData("LONG", LONG, 5, "10");
        super.addDictData("DOUBLE", DOUBLE, 6, "10");
        super.addDictData("DATETIME", DATETIME, 7, "10");
    }

    /**
     * 获取字段可用数量
     *
     * @param fieldType
     * @return
     */
    public static int getFieldTypeLimit(String fieldType) {
        Optional<DictDataRespDTO> findFirst = dictDataApi.getDictDataList(TYPE, DictModuleEnum.CMS, getCurrentSite())
                .stream()
                .filter(d -> d.getValue().equals(fieldType))
                .findFirst();
        return findFirst.map(sysDictData -> NumberUtils.toInt(sysDictData.getRemark())).orElse(0);
    }

    public static boolean isLongField(String fieldType) {
        return LONG.equalsIgnoreCase(fieldType);
    }

    public static boolean isDoubleField(String fieldType) {
        return DOUBLE.equalsIgnoreCase(fieldType);
    }

    public static boolean isDateField(String fieldType) {
        return DATETIME.equalsIgnoreCase(fieldType);
    }

    public static boolean isStringField(String fieldType) {
        return ArrayUtils.contains(fieldType, STRING_FIELD);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
