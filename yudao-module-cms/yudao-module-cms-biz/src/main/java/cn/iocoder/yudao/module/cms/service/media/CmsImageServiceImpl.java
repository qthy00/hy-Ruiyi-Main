package cn.iocoder.yudao.module.cms.service.media;

import cn.iocoder.yudao.module.cms.dal.dao.CmsImageDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.media.BCmsImageMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsImageMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 图片 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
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

    @Override
    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        int pageSize = 500;
        // 删除图集内容数据
        try {
            long total = this.dao().lambdaQuery()
                    .eq(CmsImageDO::getSiteId, siteId).count();
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除图片内容数据：" + (i * pageSize) + "/" + total);
                List<Long> imageIds = this.dao().lambdaQuery()
                        .select(List.of(CmsImageDO::getId))
                        .eq(CmsImageDO::getSiteId, siteId)
                        .page(new Page<>(0, pageSize, false))
                        .getRecords().stream().map(CmsImageDO::getId).toList();
                this.dao().removeBatchByIds(imageIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除图片内容错误：" + e.getMessage());
            log.error("Delete cms_image failed on site[{}] delete", siteId);
        }
        // 删除图集内容备份数据
        try {
            BCmsImageMapper backupMapper = this.dao().getBackupMapper();
            long total = backupMapper.selectCount(new LambdaQueryWrapper<BCmsImage>()
                    .eq(BCmsImage::getSiteId, siteId));
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除图片内容备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = backupMapper.selectPage(
                        new Page<>(0, pageSize, false),
                        new LambdaQueryWrapper<BCmsImage>().select(List.of(BCmsImage::getId))
                                .eq(BCmsImage::getSiteId, siteId)
                ).getRecords().stream().map(BCmsImage::getBackupId).toList();
                backupMapper.deleteBatchIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除图片内容备份错误：" + e.getMessage());
            log.error("Delete cms_image failed on site[{}] delete", siteId);
        }
    }

}