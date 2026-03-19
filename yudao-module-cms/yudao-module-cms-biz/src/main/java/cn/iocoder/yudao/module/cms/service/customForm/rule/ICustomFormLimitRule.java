package cn.iocoder.yudao.module.cms.service.customForm.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import org.springframework.core.Ordered;

import java.util.Map;


/**
 * @author Lilia
 * @Description 自定义表单校验规则接口
 * @date 2025/5/3 09:38
 **/
public interface ICustomFormLimitRule extends Ordered {

    String BEAN_PREFIX = "CustomFormLimitRule_";

    String getId();

    String getName();

    boolean check(CmsCustomFormDO form, Map<String, Object> dataMap);
}
