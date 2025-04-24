package cn.iocoder.yudao.module.cms.service.content.media;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsImageDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsImageDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsImageMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.CmsImageMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;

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

    private final BCmsImageDAO backupDAO;

    private final CmsImageMapper imageMapper;

    private final BCmsImageMapper backupMapper;

    @Override
    public CmsImageDAO dao() {
        return new CmsImageDAO(imageMapper, backupMapper, backupDAO);
    }

    @Override
    public List<CmsImageDO> getAlbumImages(Long contentId) {
        return this.dao().lambdaQuery().eq(CmsImageDO::getContentId, contentId).list();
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
                backupMapper.deleteByIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除图片内容备份错误：" + e.getMessage());
            log.error("Delete cms_image failed on site[{}] delete", siteId);
        }
    }

}