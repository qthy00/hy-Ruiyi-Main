package cn.iocoder.yudao.module.cms.service.media;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsVideoMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 视频 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsVideoServiceImpl implements CmsVideoService {

    @Resource
    private CmsVideoMapper videoMapper;

    @Override
    public Long createVideo(CmsVideoSaveReqVO createReqVO) {
        // 插入
        CmsVideoDO video = BeanUtils.toBean(createReqVO, CmsVideoDO.class);
        videoMapper.insert(video);
        // 返回
        return video.getId();
    }

    @Override
    public void updateVideo(CmsVideoSaveReqVO updateReqVO) {
        // 校验存在
        validateVideoExists(updateReqVO.getId());
        // 更新
        CmsVideoDO updateObj = BeanUtils.toBean(updateReqVO, CmsVideoDO.class);
        videoMapper.updateById(updateObj);
    }

    @Override
    public void deleteVideo(Long id) {
        // 校验存在
        validateVideoExists(id);
        // 删除
        videoMapper.deleteById(id);
    }

    private void validateVideoExists(Long id) {
        if (videoMapper.selectById(id) == null) {
            throw exception(VIDEO_NOT_EXISTS);
        }
    }

    @Override
    public CmsVideoDO getVideo(Long id) {
        return videoMapper.selectById(id);
    }

    @Override
    public PageResult<CmsVideoDO> getVideoPage(CmsVideoPageReqVO pageReqVO) {
        return videoMapper.selectPage(pageReqVO);
    }

}