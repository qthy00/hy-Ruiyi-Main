package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentOpLogSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.content.CmsContentOpLogService;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description 内容操作日志工具类
 * @date 2025/3/4 06:05
 **/
public class ContentLogUtils {

    private static final CmsContentOpLogService contentOpLogService = SpringUtils.getBean(CmsContentOpLogService.class);

    private static final AsyncTaskManager asyncTaskManager = SpringUtils.getBean(AsyncTaskManager.class);

    public static void addLog(String opType, CmsContentDO content) {
        addLog(opType, content, null);
    }


    public static void addLog(String opType, CmsContentDO content, String details) {
        asyncTaskManager.execute(() -> {
            CmsContentOpLogSaveReqVO opLog = new CmsContentOpLogSaveReqVO();
            opLog.setSiteId(content.getSiteId());
            opLog.setContentId(content.getId());
            opLog.setType(opType);
            opLog.setDetails(details);
            opLog.setLogTime(LocalDateTime.now());
            contentOpLogService.createContentOpLog(opLog);
        });
    }
}
