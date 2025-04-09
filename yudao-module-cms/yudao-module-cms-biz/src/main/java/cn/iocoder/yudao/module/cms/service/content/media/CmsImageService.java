package cn.iocoder.yudao.module.cms.service.content.media;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsImageDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;

/**
 * 图片 Service 接口
 *
 * @author Lilia
 */
public interface CmsImageService extends HasDAO<CmsImageDAO> {

    /**
     * 获取图集中的图片列表
     *
     * @param contentId 内容ID
     */
    List<CmsImageDO> getAlbumImages(Long contentId);

    void beforeSiteDelete(CmsSiteDO site);
}