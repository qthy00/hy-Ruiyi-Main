package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 校验重复标题策略
 * @date 2025/3/1 20:29
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + RepeatTitleCheckProperty.ID)
public class RepeatTitleCheckProperty implements CmsPropertyService {
    public final static String ID = "RepeatTitleCheck";

    static UseType[] UseTypes = new UseType[] { UseType.Site };

    public static final String CheckType_None = "0"; // 不校验
    public static final String CheckType_Site = "1"; // 全站校验
    public static final String CheckType_Catalog = "2"; // 栏目校验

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
        return "校验重复标题策略";
    }

    @Override
    public boolean validate(String value) {
        return StringUtils.isEmpty(value) || StringUtils.equalsAny(value, StringUtils.EMPTY, CheckType_None,
                CheckType_Site, CheckType_Catalog);
    }

    @Override
    public String defaultValue() {
        return CheckType_None;
    }

    public static String getValue(Map<String, String> firstConfigProps) {
        String value = ConfigPropertyUtils.getStringValue(ID, firstConfigProps);
        return StringUtils.isEmpty(value) ? CheckType_None : value;
    }
}
