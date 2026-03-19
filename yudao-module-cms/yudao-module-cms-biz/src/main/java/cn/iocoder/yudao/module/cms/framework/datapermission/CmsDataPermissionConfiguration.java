package cn.iocoder.yudao.module.cms.framework.datapermission;

import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * cms 模块的数据权限 Configuration
 *
 * @author Lilia
 */
@Configuration(proxyBeanMethods = false)
public class CmsDataPermissionConfiguration {

    @Bean
    public DeptDataPermissionRuleCustomizer cmsDeptDataPermissionRuleCustomizer() {
        return rule -> {
            // dept
            rule.addDeptColumn(CmsSiteDO.class);
        };
    }

}
