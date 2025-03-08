package cn.iocoder.yudao.module.search.properties;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否开启索引
 * @date 2025/3/6 22:18
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableIndexProperty.ID)
public class EnableIndexProperty implements CmsPropertyService {
    public final static String ID = "EnableIndex";

    private final static Boolean DEFAULT_VALUE = YesOrNo.YES;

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
        return "是否开启索引";
    }

    @Override
    public Boolean defaultValue() {
        return DEFAULT_VALUE;
    }

    public static Boolean getValue(Map<String, String> firstConfigProps, Map<String, String> secondConfigProps) {
        String v = ConfigPropertyUtils.getStringValue(ID, firstConfigProps, secondConfigProps);
        boolean value = YesOrNo.isYes(Boolean.valueOf(v));
        if (StringUtils.isEmpty(v)) {
            value = DEFAULT_VALUE;
        }
        return YesOrNo.isYes(value) ? value : YesOrNo.NO;
    }
}
