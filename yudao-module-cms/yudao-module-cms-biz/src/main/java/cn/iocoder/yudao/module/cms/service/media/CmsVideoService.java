package cn.iocoder.yudao.module.cms.service.media;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 视频 Service 接口
 *
 * @author Lilia
 */
public interface CmsVideoService {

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