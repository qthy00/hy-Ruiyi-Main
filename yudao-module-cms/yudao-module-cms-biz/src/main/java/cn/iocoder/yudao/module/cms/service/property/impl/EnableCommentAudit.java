package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.Map;

/**
 * @author Lilia
 * @Description 评论是否需要审核
 * @date 2025/3/1 20:16
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableCommentAudit.ID)
public class EnableCommentAudit implements CmsPropertyService {
    public final static String ID = "EnableCommentAudit";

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
        return "评论是否需要审核";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.YES;
    }

    public static boolean getValue(Map<String, String> props) {
        String v = ConfigPropertyUtils.getStringValue(ID, props);
        boolean value = YesOrNo.isYes(Boolean.valueOf(v));
        if (StringUtils.isEmpty(v)) {
            value = true;
        }
        return value;
    }
}

