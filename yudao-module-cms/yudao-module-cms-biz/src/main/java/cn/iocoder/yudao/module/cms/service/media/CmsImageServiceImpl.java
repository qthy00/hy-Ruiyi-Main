package cn.iocoder.yudao.module.cms.service.media;

import cn.iocoder.yudao.module.cms.dal.dao.CmsImageDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsImageMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 图片 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsImageServiceImpl implements CmsImageService {

    @Resource
    private CmsImageMapper imageMapper;

    private final CmsImageDAO dao;

    @Override
    public CmsImageDAO dao() {
        return null;
    }

    @Override
    public List<CmsImageDO> getAlbumImages(Long contentId) {
        return this.dao().lambdaQuery().eq(CmsImageDO::getContentId, contentId).list();
    }

    @Override
    public Long createImage(CmsImageSaveReqVO createReqVO) {
        // 插入
        CmsImageDO image = BeanUtils.toBean(createReqVO, CmsImageDO.class);
        imageMapper.insert(image);
        // 返回
        return image.getId();
    }

    @Override
    public void updateImage(CmsImageSaveReqVO updateReqVO) {
        // 校验存在
        validateImageExists(updateReqVO.getId());
        // 更新
        CmsImageDO updateObj = BeanUtils.toBean(updateReqVO, CmsImageDO.class);
        imageMapper.updateById(updateObj);
    }

    @Override
    public void deleteImage(Long id) {
        // 校验存在
        validateImageExists(id);
        // 删除
        imageMapper.deleteById(id);
    }

    private void validateImageExists(Long id) {
        if (imageMapper.selectById(id) == null) {
            throw exception(IMAGE_NOT_EXISTS);
        }
    }

    @Override
    public CmsImageDO getImage(Long id) {
        return imageMapper.selectById(id);
    }

    @Override
    public PageResult<CmsImageDO> getImagePage(CmsImagePageReqVO pageReqVO) {
        return imageMapper.selectPage(pageReqVO);
    }

}