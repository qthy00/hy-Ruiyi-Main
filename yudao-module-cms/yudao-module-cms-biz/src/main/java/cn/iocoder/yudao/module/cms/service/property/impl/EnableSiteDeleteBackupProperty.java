package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 21:32
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableSiteDeleteBackupProperty.ID)
public class EnableSiteDeleteBackupProperty implements CmsPropertyService {

    public final static String ID = "EnableSiteDeleteBackup";

    static UseType[] UseTypes = new UseType[] { UseType.Site };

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
        return "站点删除备份";
    }

    @Override
    public String defaultValue() {
        return YesOrNo.NO.toString();
    }

    public static boolean getValue(Map<String, String> props) {
        String v = ConfigPropertyUtils.getStringValue(ID, props);
        if (StringUtils.isEmpty(v)) {
            v = YesOrNo.NO.toString();
        }
        return YesOrNo.isYes(v.equals(YesOrNo.YES.toString()));
    }
}
