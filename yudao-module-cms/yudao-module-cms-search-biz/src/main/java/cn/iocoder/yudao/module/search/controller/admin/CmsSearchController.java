package cn.iocoder.yudao.module.search.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.dal.doc.DeleteWithLocks;
import cn.iocoder.yudao.module.search.dal.doc.ESContent;
import cn.iocoder.yudao.module.search.dal.redis.dto.CmsQuestionRedisDAO;
import cn.iocoder.yudao.module.search.service.CmsSearchService;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import cn.iocoder.yudao.module.search.dal.doc.CmsQuestionDoc;
import cn.iocoder.yudao.module.search.service.QuestionIndexService;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import cn.iocoder.yudao.module.search.vo.ESQuestionVO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.ES_CONNECT_FAIL;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:02
 **/
@Tag(name = "管理后台 - 全文检索")
@RestController
@RequestMapping("/cms/search")
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsSearchController {

    private final AdminUserApi adminUserApi;

    private final CmsSearchService searchService;

    private final CmsContentService contentService;

    private final ContentIndexService contentIndexService;

    private final QuestionIndexService questionIndexService;

    private final AsyncTaskManager asyncTaskManager;

    private final CmsQuestionRedisDAO questionRedisDAO;

    private void checkElasticSearchEnabled() {
        boolean unavailable = this.contentIndexService.isElasticSearchUnavailable();
        if (unavailable) {
            throw exception(ES_CONNECT_FAIL);
        }
    }

    @GetMapping("/question")
    @Operation(summary = "全文检索题目列表")
    @PreAuthorize("@ss.hasPermission('cms:search:query')")
    public CommonResult<PageResult<CmsQuestionDoc>> searchQuestion(@Valid CmsSearchQuestionReqVO reqVO) {
        return success(searchService.queryDocument(reqVO));
    }

    @GetMapping("/fp")
    @Operation(summary = "给所有数据加上指纹")
    @Parameter(name = "size", description = "批量数", required = true, example = "100")
    public CommonResult<Boolean> insertFingerprint(@RequestParam("size") int size) {
        searchService.updateFingerprint(size);
        return success(true);
    }


    @PostMapping("/task/start")
    @Operation(summary = "查询重复数据")
    public CommonResult<String> startSearchTask(@Valid CmsSearchQuestionReqVO reqVO) {
        AsyncTask task = searchService.startSearchTask(reqVO);
        return success(task.getTaskId());
    }


    @GetMapping("/task/page")
    public CommonResult<PageResult<List<ESQuestionVO>>> getGroupPage(@RequestParam String taskId,
                                                                     @RequestParam int pageNo,
                                                                     @RequestParam int pageSize
    ) {
        PageResult<List<ESQuestionVO>> page = searchService.getGroupPage(taskId, pageNo, pageSize);
        return success(page);
    }


    @PostMapping("/batch-merge")
    @Operation(summary = "批量合并")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<String> updateQuestionDuplicationBatch() {
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);

        String taskId = UUID.randomUUID().toString();
        AsyncTask task = new AsyncTask(taskId) {
            @Override
            public void run0() {
                try {
                    int pageNo = 1;
                    final int pageSize = 100;
                    long processedCount = 0;
                    List<Long> toDelete = new ArrayList<>();
                    List<String> allLocks = new ArrayList<>();
                    final int BATCH_DELETE_SIZE = 1000; // 批量删除阈值
                    // 首次获取总数并固定，避免中间数据变化导致进度异常
                    PageResult<List<ESQuestionVO>> firstPage = searchService.getGroupPage(pageNo, pageSize);
                    long total = firstPage.getTotal();
                    if (total <= 0) {
                        setProgressInfo(100, "无重复问题组，无需处理");
                        return;
                    }

                    while (true) {
                        PageResult<List<ESQuestionVO>> page = (pageNo == 1) ? firstPage : searchService.getGroupPage(pageNo, pageSize);
                        List<List<ESQuestionVO>> groupList = page.getList();

                        if (CollUtil.isEmpty(groupList)) {
                            break;
                        }

                        for (List<ESQuestionVO> group : groupList) {
                            processedCount++;
                            int progress = (int) Math.min(processedCount * 100 / total, 100);
                            setProgressInfo(progress, String.format("正在合并【%d/%d】", processedCount, total));
                            // 获取待删除ID时加锁，避免并发处理
                            DeleteWithLocks deleteWithLocks = searchService.getContentIdsForRemoval(group, taskId);
                            List<Long> toDeleteContentIds = deleteWithLocks.getContentIds();
                            List<String> groupLocks = deleteWithLocks.getLockKeys();

                            if (!toDeleteContentIds.isEmpty()) {
                                toDelete.addAll(toDeleteContentIds);
                                allLocks.addAll(groupLocks);
                                // 达到阈值时批量删除，释放内存
                                if (toDelete.size() >= BATCH_DELETE_SIZE) {
                                    try{
                                        contentService.deleteContent(taskId, toDelete, user);
                                    }finally {
                                        questionRedisDAO.releaseLocks(groupLocks, taskId);
                                    }

                                    toDelete.clear();
                                    allLocks.clear();
                                }
                            }
                        }
                        pageNo++;
                    }

                    if(!toDelete.isEmpty()){
                        try{
                            contentService.deleteContent(taskId, toDelete, user);
                        }finally {
                            questionRedisDAO.releaseLocks(allLocks, taskId);
                        }
                    }
                    setProgressInfo(100, "合并完成");
                } catch (Exception e) {
                    log.error("批量合并重复问题失败", e);
                    setProgressInfo(-1, "合并失败: " + e.getMessage());
                }
            }
        };
        asyncTaskManager.execute(task);
        return success(task.getTaskId());
    }



    @GetMapping("/contents")
    @Operation(summary = "查询内容数据分页")
    @PreAuthorize("@ss.hasPermission('cms:search:query')")
    public CommonResult<PageResult<ESContentVO>> selectDocumentList(@Valid CmsSearchPageReqVO reqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.checkElasticSearchEnabled();
        PageResult<ESContentVO> pageResult = searchService.selectDocumentList(reqVO, siteId);
        return success(pageResult);
    }

    @GetMapping("/content/{contentId}")
    @Operation(summary = "查询指定内容数据")
    @PreAuthorize("@ss.hasPermission('cms:search:query')")
    public CommonResult<ESContent> selectDocumentList(@PathVariable(value = "contentId") Long contentId) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.checkElasticSearchEnabled();
        ESContent source = this.contentIndexService.getContentDocDetail(siteId, contentId);
        return success(source);
    }


    @DeleteMapping("/contents")
    @Operation(summary = "删除索引")
    @PreAuthorize("@ss.hasPermission('cms:search:delete')")
    @Parameter(name = "contentIds", description = "内容ID", required = true, example = "1")
    public CommonResult<Boolean> deleteDocuments(@RequestBody @NotEmpty List<Long> contentIds) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        this.checkElasticSearchEnabled();
        this.contentIndexService.deleteContentDoc(siteId, contentIds);
        return success(true);
    }


    @PostMapping("/build/{contentId}")
    @Operation(summary = "重建内容索引")
    @PreAuthorize("@ss.hasPermission('cms:search:update')")
    public CommonResult<Boolean> buildContentIndex(@PathVariable("contentId") Long contentId) {
        this.checkElasticSearchEnabled();
        CmsContentDO content = this.contentService.dao().getById(contentId);
        if (content == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
        }
        IContentType ct = ContentCoreUtils.getContentType(content.getContentType());
        IContent<?> icontent = ct.loadContent(content);
        this.contentIndexService.createContentDoc(icontent);
        return success(true);
    }

    @PostMapping("/rebuild")
    @Operation(summary = "重建全站索引")
    @PreAuthorize("@ss.hasPermission('cms:search:update')")
    public CommonResult<String> rebuildAllIndex() {
        this.checkElasticSearchEnabled();
        Long siteId = ServletUtils.getCurrentSite();
        AsyncTask task = this.contentIndexService.rebuildAll(siteId);
        return success(task.getTaskId());
    }


    @GetMapping("/rebuild-question")
    @Operation(summary = "重建全站题目索引")
    @PreAuthorize("@ss.hasPermission('cms:search:update')")
    public CommonResult<String> rebuildAllQuestionIndex() {
        this.checkElasticSearchEnabled();
        Long siteId = ServletUtils.getCurrentSite();
        AsyncTask task = this.questionIndexService.rebuildAll(siteId);
        return success(task.getTaskId());
    }
}
