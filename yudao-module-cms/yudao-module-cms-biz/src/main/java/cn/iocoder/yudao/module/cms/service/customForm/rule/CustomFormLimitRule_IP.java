package cn.iocoder.yudao.module.cms.service.customForm.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormData;
import cn.iocoder.yudao.module.cms.dal.mysql.customForm.CmsCustomFormDataMapper;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormMetaModelType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description CustomFormLimitRule_IP
 * @date 2025/5/3 09:39
 **/
@Order(2)
@RequiredArgsConstructor
@Component(ICustomFormLimitRule.BEAN_PREFIX + CustomFormLimitRule_IP.ID)
public class CustomFormLimitRule_IP implements ICustomFormLimitRule {

    public static final String ID = "IP";

    private final CmsCustomFormDataMapper customFormDataMapper;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "IP";
    }

    @Override
    public boolean check(CmsCustomFormDO form, Map<String, Object> dataMap) {
        Object ipAddr = MapUtils.getString(dataMap, CmsCustomFormMetaModelType.FIELD_CLIENT_IP.getCode());
        Long count = customFormDataMapper.selectCount(new LambdaQueryWrapper<CmsCustomFormData>()
                .eq(CmsCustomFormData::getModelId, form.getId())
                .eq(CmsCustomFormData::getClientIp, ipAddr));
        return count == 0;
    }

    @Override
    public int getOrder() {
        return 2;
    }
}
