package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionCheckDTO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionSaveDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked.CmsExamQuestionUncheckedService;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContent;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContentType;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS_QUESTION;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 21:21
 **/
@Tag(name = "管理后台 - 考试类信息主表 - 正常信息")
@RestController
@RequestMapping("/cms/question")
@Validated
@RequiredArgsConstructor
public class CmsQuestionController {

    private final AdminUserApi adminUserApi;

    private final CmsContentService contentService;

    private final CmsQuestionService questionService;

    private final CmsExamQuestionUncheckedService cmsQuestionUncheckedService;

    private final AsyncTaskManager asyncTaskManager;


    @PostMapping("/checked")
    @Operation(summary = "审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<Boolean> createQuestionFromUncheck(HttpServletRequest request) throws IOException {
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(QuestionContentType.ID);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        this.contentService.addContent(content);
        //归档
        QuestionContent questionContent = (QuestionContent) content;
        List<CmsQuestionDO> questionList = questionContent.getExtendEntity();
        cmsQuestionUncheckedService.archive(questionList);
        return success(true);
    }

    @PostMapping("/batch-checked")
    @Operation(summary = "批量审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Boolean> createQuestionFromUncheckBatch(@Valid @RequestBody CmsQuestionCheckDTO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        if (!IdUtils.validate(siteId) || !IdUtils.validate(userId)) {
            return error(1_030_004_053, "系统异常错误");
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        cmsQuestionUncheckedService.handleUncheckedBatch(reqVO, siteId, user);
        return success(true);
    }


    @PutMapping("/update-checked")
    @Operation(summary = "合并信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<String> updateQuestionDuplication(@Valid @RequestBody CmsQuestionSaveDTO dto) {

        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 题目扩展信息
        List<CmsQuestionDO> questionList = dto.getQuestionList();
        if(CollUtil.isEmpty(questionList)){
            throw exception(CONTENT_NOT_EXISTS_QUESTION);
        }

        if(StringUtils.isNotBlank(contentEntity.getTitle())){
            String title = Jsoup.parse(questionList.getFirst().getContent()).text();
            if(questionList.size()>1){
                title = Jsoup.parse(questionList.getFirst().getParentQuestion()).text();
            }
            contentEntity.setTitle(StrUtils.truncate(title));
        }

        QuestionContent content = new QuestionContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(questionList);

        content.setOperator(user);
        AsyncTask task = this.contentService.saveContent(content);

        // 2. 删除其他数据
        if(CollUtil.isNotEmpty(dto.getContentIds())){
            String taskId = UUID.randomUUID().toString();
            contentService.deleteContent(taskId, dto.getContentIds(), user);
        }
        return success(task.getTaskId());
    }

    @PutMapping("/non-duplication")
    @Operation(summary = "标记题目为不重复")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestionNonDuplicate(@RequestBody CmsExamDeleteReqVO reqVO) {
        questionService.updateDuplicationStatus(reqVO.getIds());
        return success(true);
    }



    @PostMapping("/batch-merge")
    @Operation(summary = "批量合并")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<String> updateQuestionDuplicationBatch(@RequestBody CmsExamDeleteReqVO reqVO) {
        if(CollUtil.isEmpty(reqVO.getIdsList())) return error(1_030_004_053, "系统异常错误");

        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);

        String taskId = UUID.randomUUID().toString();
        AsyncTask task = new AsyncTask() {
            @Override
            public void run0() {
                int total = reqVO.getIdsList().size();
                int count = 1;
                for (List<Long> ids : reqVO.getIdsList()) {
                    setProgressInfo(count * 100 / total, "正在合并【"+count+"/"+total+"】");
                    List<CmsQuestionDO> questionList = questionService.dao().lambdaQuery()
                            .in(CmsQuestionDO::getId, ids)
                            .list();

                    List<Long> toDeleteContentIds = questionService.getContentIdsForRemoval(questionList);

                    if (!toDeleteContentIds.isEmpty()) {
                        contentService.deleteContent(taskId, toDeleteContentIds, user);
                    }
                    count++;
                }
                setProgressInfo(100, "合并完成");
            }
        };
        asyncTaskManager.execute(task);
        return success(task.getTaskId());
    }




}