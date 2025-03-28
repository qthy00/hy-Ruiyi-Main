package cn.iocoder.yudao.module.cms.publish.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 内容静态化目录规则：{catalog.path}/yyyy-MM-dd/
 * @date 2025/3/4 04:12
 **/
@Component(IContentPathRule.BEAN_PREFIX + ContentPathRule_DateStr.ID)
public class ContentPathRule_DateStr implements IContentPathRule {

    public static final String ID = "DateStr";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "按/年-月-日/划分";
    }

    @Override
    public String getDirectory(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content) {
        return catalog.getClassUrl() + content.getPublishDate().getYear() + "-"
                + content.getPublishDate().getMonthValue() + "-" +content.getPublishDate().getDayOfMonth() + "/";
    }
}
