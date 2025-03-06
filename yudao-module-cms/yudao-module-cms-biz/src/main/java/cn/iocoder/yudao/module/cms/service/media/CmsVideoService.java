package cn.iocoder.yudao.module.cms.service.media;

import java.io.IOException;
import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.module.cms.dal.dao.CmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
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
     * @param operator 操作人
     */
    CmsResourceDO videoScreenshot(CmsSiteDO site, String videoPath, Long timestamp, LoginUser operator)
            throws EncoderException, IOException;


    /**
     * 创建视频
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createVideo(@Valid CmsVideoSaveReqVO createReqVO);

    /**
     * 更新视频
     *
     * @param updateReqVO 更新信息
     */
    void updateVideo(@Valid CmsVideoSaveReqVO updateReqVO);

    /**
     * 删除视频
     *
     * @param id 编号
     */
    void deleteVideo(Long id);

    /**
     * 获得视频
     *
     * @param id 编号
     * @return 视频
     */
    CmsVideoDO getVideo(Long id);

    /**
     * 获得视频分页
     *
     * @param pageReqVO 分页查询
     * @return 视频分页
     */
    PageResult<CmsVideoDO> getVideoPage(CmsVideoPageReqVO pageReqVO);

}