package cn.iocoder.yudao.module.cms.publish;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;

/**
 * @author Lilia
 * @Description ContentPathRule
 * @date 2025/2/26 18:04
 **/
public interface IContentPathRule {

    String BEAN_PREFIX = "ContentPathRule_";

    String getId();

    String getName();

    String getDirectory(CmsSiteDO site, CmsColumnDO catalog, CmsContentDO content);
}
