package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 自定义表单提交开启验证码
 * @date 2025/3/1 20:20
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableCustomFormCaptcha.ID)
public class EnableCustomFormCaptcha implements CmsPropertyService {
    public final static String ID = "EnableCustomFormCaptcha";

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
        return "自定义表单提交开启验证码";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.NO;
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
