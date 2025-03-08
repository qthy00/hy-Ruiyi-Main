package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 内容列表页的每页默认条数
 * @date 2025/2/26 17:17
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + CatalogPageSizeProperty.ID)
public class CatalogPageSizeProperty implements CmsPropertyService {

    public final static String ID = "CatalogPageSize";

    static UseType[] UseTypes = new UseType[] { UseType.Site, UseType.Catalog };

    @Override
    public UseType[] getUseTypes() {
        return UseTypes;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "内容列表页的每页默认条数";
    }

    @Override
    public boolean validate(String value) {
        return StringUtils.isEmpty(value) || NumberUtils.isCreatable(value);
    }

    @Override
    public Integer defaultValue() {
        return -1;
    }

    @Override
    public Integer getPropValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, getId());
        if (NumberUtils.isDigits(string)) {
            return NumberUtils.toInt(string);
        }
        return defaultValue();
    }

    public static int getValue(Map<String, String> catalogProps, Map<String, String> siteProps) {
        int pageSize = ConfigPropertyUtils.getIntValue(ID, catalogProps);
        if (pageSize < 1) {
            pageSize = ConfigPropertyUtils.getIntValue(ID, siteProps);
        }
        return pageSize;
    }
}