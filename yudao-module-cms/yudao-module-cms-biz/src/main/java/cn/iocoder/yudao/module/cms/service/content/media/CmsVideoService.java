package cn.iocoder.yudao.module.cms.service.content.media;

import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import ws.schild.jave.EncoderException;

/**
 * 视频 Service 接口
 *
 * @author Lilia
 */
public interface CmsVideoService extends HasDAO<CmsVideoDAO> {



    /**
     * 获取视频集视频列表
     *
     * @param contentId 内容ID
     * @return 视频列表
     */
    List<CmsVideoDO> getAlbumVideoList(Long contentId);

    /**
     * 处理视频信息
     *
     * @param video 视频数据
     */
    void progressVideoInfo(CmsVideoDO video);

    /**
     * 视频截图
     *
     * @param site 站点
     * @param videoPath 视频路径
     * @param timestamp 时间戳
     */
    CmsResourceDO videoScreenshot(CmsSiteDO site, String videoPath, Long timestamp)
            throws EncoderException, IOException;


}