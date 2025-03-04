package cn.iocoder.yudao.module.cms.publish.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 内容静态化目录规则：{catalog.path}/yyyy/
 * @date 2025/3/4 04:15
 **/
@Component(IContentPathRule.BEAN_PREFIX + ContentPathRule_Year.ID)
public class ContentPathRule_Year implements IContentPathRule {

    public static final String ID = "Year";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "{CONTENT_PATH_RULE." + ID + "}";
    }

    @Override
    public String getDirectory(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content) {
        return catalog.getClassUrl() + content.getPublishDate().getYear() + "/";
    }
}
