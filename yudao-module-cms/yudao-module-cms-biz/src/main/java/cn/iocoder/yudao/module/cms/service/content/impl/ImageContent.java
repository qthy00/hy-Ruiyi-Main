package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.media.CmsImageService;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:19
 **/
public class ImageContent extends AbstractContent<List<CmsImageDO>> {

    private CmsImageService imageService;

    @Override
    public String getContentType() {
        return ImageContentType.ID;
    }

    @Override
    protected void add0() {
        if (!hasExtendEntity()) {
            return;
        }
        List<CmsImageDO> images = this.getExtendEntity();
        if (StrUtils.isNotEmpty(images)) {
            for (long i = 0; i < images.size(); i++) {
                CmsImageDO image = images.get((int) i);
                image.setId(IdUtils.getSnowflakeId());
                image.setContentId(this.getContentEntity().getId());
                image.setSiteId(this.getContentEntity().getSiteId());
                image.setFormat(FileExUtils.getExtension(image.getPath()));
                image.setSortFlag(i);
            }
            this.getImageService().dao().saveBatch(images);
        }
    }

    @Override
    protected void save0() {
        if (!this.hasExtendEntity()) {
            this.getImageService().dao().remove(new LambdaQueryWrapper<CmsImageDO>().eq(CmsImageDO::getContentId,
                    this.getContentEntity().getId()));
            return;
        }
        // 图片数处理
        List<CmsImageDO> imageList = this.getExtendEntity();
        // 先删除数据
        List<Long> updateImageIds = imageList.stream().map(CmsImageDO::getId)
                .filter(IdUtils::validate).toList();
        this.getImageService().dao()
                .remove(new LambdaQueryWrapper<CmsImageDO>()
                        .eq(CmsImageDO::getContentId, this.getContentEntity().getId())
                        .notIn(!updateImageIds.isEmpty(), CmsImageDO::getId, updateImageIds));
        for (long i = 0; i < imageList.size(); i++) {
            CmsImageDO image = imageList.get((int) i);
            if (IdUtils.validate(image.getId())) {
                image.setSortFlag(i);
                this.getImageService().dao().updateById(image);
            } else {
                image.setId(IdUtils.getSnowflakeId());
                image.setContentId(this.getContentEntity().getId());
                image.setSiteId(this.getContentEntity().getSiteId());
                image.setFormat(FileExUtils.getExtension(image.getPath()));
                image.setSortFlag(i);
                this.getImageService().dao().save(image);
            }
        }
    }

    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getImageService().dao().deleteByContentIdAndBackup(
                    this.getContentEntity().getId(),
                    this.getOperatorUName()
            );
        }
    }

    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            List<CmsImageDO> albumImages = this.getImageService().getAlbumImages(this.getContentEntity().getId());
            for (CmsImageDO image : albumImages) {
                image.setId(IdUtils.getSnowflakeId());
                image.setContentId(newContent.getId());
                image.setSiteId(newContent.getSiteId());
                this.getImageService().dao().save(image);
            }
        }
    }

    private CmsImageService getImageService() {
        if (this.imageService == null) {
            this.imageService = SpringUtils.getBean(CmsImageService.class);
        }
        return this.imageService;
    }

    @Override
    public void moveTo0() {}
}