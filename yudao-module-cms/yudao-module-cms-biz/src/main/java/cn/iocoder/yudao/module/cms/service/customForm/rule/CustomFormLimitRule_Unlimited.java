package cn.iocoder.yudao.module.cms.service.customForm.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description CustomFormLimitRule_Unlimited
 * @date 2025/5/3 09:41
 **/
@Order(1)
@RequiredArgsConstructor
@Component(ICustomFormLimitRule.BEAN_PREFIX + CustomFormLimitRule_Unlimited.ID)
public class CustomFormLimitRule_Unlimited implements ICustomFormLimitRule {

    public static final String ID = "Unlimited";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "无限制";
    }

    @Override
    public boolean check(CmsCustomFormDO form, Map<String, Object> dataMap) {
        return true;
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
