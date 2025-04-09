package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.content.media.CmsImageService;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * @author Lilia
 * @Description 图集内容扩展内容核心数据处理器
 * @date 2025/3/14 16:57
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageCoreDataHandler implements ICoreDataHandler {

    private final CmsImageService imageService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_image
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出图集内容数据");
        int pageSize = 200;
        long offset = 0;
        int fileIndex = 1;
        while (true) {
            LambdaQueryWrapper<CmsImageDO> q = new LambdaQueryWrapper<CmsImageDO>()
                    .eq(CmsImageDO::getSiteId, context.getSite().getId())
                    .gt(CmsImageDO::getId, offset)
                    .orderByAsc(CmsImageDO::getId);
            Page<CmsImageDO> page = imageService.dao().page(new Page<>(1, pageSize, false), q);
            if (!page.getRecords().isEmpty()) {
                context.saveData(CmsImageDO.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                if (page.getRecords().size() < pageSize) {
                    break;
                }
                offset = page.getRecords().get(page.getRecords().size() - 1).getContentId();
                fileIndex++;
            } else {
                break;
            }
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        // cms_image
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入图集内容数据");
        List<File> files = context.readDataFiles(CmsImageDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsImageDO> list = JsonUtils.parseArray(f, CmsImageDO.class);
            for (CmsImageDO data : list) {
                Long oldImageId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    data.setContentId(context.getContentIdMap().get(data.getContentId()));
                    data.setCreator(context.getOperator());
                    data.setPath(context.dealInternalUrl(data.getPath()));
                    imageService.dao().save(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入图集内容数据`" + oldImageId + "`失败：" + e.getMessage());
                    log.error("Import cms_image failed: {}", data.getId(), e);
                }
            }
        });
    }
}
