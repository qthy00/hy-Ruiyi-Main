package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.cms.service.words.CmsHotWordGroupService;
import cn.iocoder.yudao.module.cms.service.words.CmsHotWordService;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordGroupService;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description 词汇管理内容核心数据处理器
 * @date 2025/3/14 17:02
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class WordContentCoreHandler implements ICoreDataHandler {

    private final CmsTagWordGroupService tagWordGroupService;

    private final CmsTagWordService tagWordService;

    private final CmsHotWordGroupService hotWordGroupService;

    private final CmsHotWordService hotWordService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        {
            AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出TAG词分组数据");
            List<CmsTagWordGroupDO> list = tagWordGroupService.selectListBySiteId(context.getSite().getId());
            
            context.saveData(CmsTagWordGroupDO.TABLE_NAME, JsonUtils.toJsonString(list));
        }
        {
            AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出TAG词数据");
            List<CmsTagWordDO> list = tagWordService.selectListBySiteId(context.getSite().getId());
                    
            context.saveData(CmsTagWordDO.TABLE_NAME, JsonUtils.toJsonString(list));
        }
        {
            AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出热词分组数据");
            List<CmsHotWordGroupDO> list = hotWordGroupService.getHotWordGroupList(context.getSite().getId());
                   
            context.saveData(CmsHotWordGroupDO.TABLE_NAME, JsonUtils.toJsonString(list));
        }
        {
            AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出热词数据");
            List<CmsHotWordDO> list = hotWordService.selectListBySiteId(context.getSite().getId());
            
            context.saveData(CmsHotWordDO.TABLE_NAME, JsonUtils.toJsonString(list));
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入TAG词分组数据");
        Map<Long, CmsTagWordGroupDO> tagGroupIdMap = new HashMap<>();

        List<File> files = context.readDataFiles(CmsTagWordGroupDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsTagWordGroupDO> list = JsonUtils.parseArray(f, CmsTagWordGroupDO.class);
            for (CmsTagWordGroupDO data : list) {
                Long oldGroupId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setOwner(context.getSite().getId().toString());
                    tagWordGroupService.validateTagWordGroupUnique(data.getOwner(), data.getId(), data.getCode());

                    data.setCreator(context.getOperator());
                    tagWordGroupService.createTagWordGroup(data);
                    tagGroupIdMap.put(oldGroupId, data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入TAG词分组数据`" + oldGroupId + "`失败：" + e.getMessage());
                    log.error("Import tag word group failed", e);
                }
            }
        });
        tagGroupIdMap.values().forEach(group -> {
            if (group.getParentId() > 0) {
                CmsTagWordGroupDO parent = tagGroupIdMap.get(group.getParentId());
                group.setParentId(parent.getId());
                tagWordGroupService.updateTagWordGroup(group);
            }
        });

        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入TAG词数据");
        files = context.readDataFiles(CmsTagWordDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsTagWordDO> list = JsonUtils.parseArray(f, CmsTagWordDO.class);
            for (CmsTagWordDO data : list) {
                Long oldTagId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setGroupId(tagGroupIdMap.get(data.getGroupId()).getId());
                    data.setOwner(context.getSite().getId().toString());
                    data.setCreator(context.getOperator());
                    tagWordService.createTagWord(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入TAG词数据`" + oldTagId + "`失败：" + e.getMessage());
                    log.error("Import tag word failed", e);
                }
            }
        });

        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入热词分组数据");
        Map<Long, Long> hotGroupIdMap = new HashMap<>();
        files = context.readDataFiles(CmsHotWordGroupDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsHotWordGroupDO> list = JsonUtils.parseArray(f, CmsHotWordGroupDO.class);
            for (CmsHotWordGroupDO data : list) {
                Long oldGroupId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setOwner(context.getSite().getId().toString());
                    hotWordGroupService.validateHotWordGroupUnique(data.getOwner(), data.getId(), data.getCode());

                    data.setCreator(context.getOperator());
                    hotWordGroupService.createHotWordGroup(data);
                    hotGroupIdMap.put(oldGroupId, data.getId());
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入热词分组数据`" + oldGroupId + "`失败：" + e.getMessage());
                    log.error("Import hot word group failed", e);
                }
            }
        });

        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入热词数据");
        files = context.readDataFiles(CmsHotWordDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsHotWordDO> list = JsonUtils.parseArray(f, CmsHotWordDO.class);
            for (CmsHotWordDO data : list) {
                Long oldWordId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setGroupId(hotGroupIdMap.get(data.getGroupId()));
                    data.setOwner(context.getSite().getId().toString());
                    data.setCreator(context.getOperator());
                    hotWordService.createHotWord(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入热词数据`" + oldWordId + "`失败：" + e.getMessage());
                    log.error("Import hot word failed", e);
                }
            }
        });
    }
}
