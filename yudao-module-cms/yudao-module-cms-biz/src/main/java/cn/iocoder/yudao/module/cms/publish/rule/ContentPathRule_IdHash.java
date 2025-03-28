package cn.iocoder.yudao.module.cms.publish.rule;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 内容静态化目录规则：{catalog.path}/{idHash}/
 * @date 2025/3/4 04:13
 **/
@Component(IContentPathRule.BEAN_PREFIX + ContentPathRule_IdHash.ID)
public class ContentPathRule_IdHash implements IContentPathRule {

    public static final String ID = "IdHash";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "按/内容ID分片/划分";
    }

    @Override
    public String getDirectory(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content) {
        return catalog.getClassUrl() + (Math.abs(content.getId().hashCode()) % 10) + "/";
    }
}
