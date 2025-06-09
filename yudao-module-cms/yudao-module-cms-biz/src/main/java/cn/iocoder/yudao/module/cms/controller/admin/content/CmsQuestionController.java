package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionSaveDTO;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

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


    //private final CmsQuestionService questionService;

    private final AdminUserApi adminUserApi;

    private final CmsContentService contentService;

    private final CmsExamQuestionUncheckedService cmsQuestionUncheckedService;


    @PostMapping("/create")
    @Operation(summary = "创建信息")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<Boolean> createQuestion(@Valid @RequestBody CmsQuestionSaveDTO createReqVO) throws IllegalAccessException {

        return success(true);
    }

    @PostMapping("/checked")
    @Operation(summary = "审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Parameter(name = "uncheckId", description = "待审核Id", required = true)
    public CommonResult<Boolean> createQuestionFromUncheck(HttpServletRequest request) throws IOException {
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(QuestionContentType.ID);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        AsyncTask task = this.contentService.addContent(content);

        //归档
        QuestionContent questionContent = (QuestionContent) content;
        List<CmsQuestionDO> questionList = questionContent.getExtendEntity();
        for (CmsQuestionDO question : questionList) {
            cmsQuestionUncheckedService.archive(question.getUncheckId(), question.getAnswer());
        }
        return success(true);
    }

    @PostMapping("/batch-checked")
    @Operation(summary = "批量审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Boolean> createQuestionFromUncheckBatch(@Valid @RequestBody CmsQuestionSaveDTO reqVO) {

        return success(true);
    }


    @PutMapping("/update")
    @Operation(summary = "更新信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestion(@Valid @RequestBody CmsQuestionSaveDTO updateReqVO) throws IllegalAccessException {

        return success(true);
    }

    @PutMapping("/update-checked")
    @Operation(summary = "合并信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestionDuplication(@Valid @RequestBody CmsQuestionSaveDTO updateReqVO) throws IllegalAccessException {

        return success(true);
    }

    @PutMapping("/non-duplication")
    @Operation(summary = "标记题目为不重复")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestionNonDuplicate(@RequestBody CmsExamDeleteReqVO reqVO) {

        return success(true);
    }



    @PutMapping("/restore")
    @Operation(summary = "还原回收站信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> restoreContent(@Valid @RequestBody CmsExamDeleteReqVO updateReqVO) throws IllegalAccessException {

        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteContent(@RequestBody CmsExamDeleteReqVO deleteReqVO) {

        return success(true);
    }

    @DeleteMapping("/recycle-delete")
    @Operation(summary = "删除回收站内信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteRecycleContent(@RequestBody CmsExamDeleteReqVO deleteReqVO) {

        return success(true);
    }


}