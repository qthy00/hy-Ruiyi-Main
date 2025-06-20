package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.SortOrder;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentEditorInitEvent;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContentType;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.property.impl.ShortTitleLabelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.SubTitleLabelProperty;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.userPreference.IncludeChildContentPreference;
import cn.iocoder.yudao.module.cms.service.userPreference.ShowContentSubTitlePreference;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentTypesProperty;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ASYNC_TASK_NOT_FOUND;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;

@Tag(name = "管理后台 - 内容信息")
@RestController
@RequestMapping("/cms/content")
@Validated
@RequiredArgsConstructor
public class CmsContentController {

    private final CmsSiteService siteService;

    private final CmsContentService contentService;

    private final CmsColumnService catalogService;

    private final AdminUserApi adminUserApi;

    private final List<IContentType> contentTypes;

    private final CmsPublishService publishService;

    private final CmsQuestionService questionService;

    private final ApplicationContext applicationContext;



    @GetMapping("/init/{catalogId}/{contentType}/{contentId}")
    @Operation(summary = "内容编辑数据初始化")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<ContentVO> initContentEditor(@PathVariable("catalogId") Long catalogId,
                                                     @PathVariable("contentType") String contentType,
                                                     @PathVariable("contentId") Long contentId) {
        Long userId = getLoginUserId();
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        // 获取初始化数据
        ContentVO vo = ct.initEditor(catalogId, contentId);
        vo.setShowSubTitle(ShowContentSubTitlePreference.getValue(userId));

        if(IdUtils.validate(catalogId)){
            CmsColumnDO catalog = catalogService.getCatalog(catalogId);
            CmsSiteDO site = siteService.getSite(catalog.getSiteId());
            String shortTitleLabel = ShortTitleLabelProperty.getValue(catalog.getConfigProps(), site.getConfigProps());
            String subTitleLabel = SubTitleLabelProperty.getValue(catalog.getConfigProps(), site.getConfigProps());
            vo.setShortTitleLabel(shortTitleLabel);
            vo.setSubTitleLabel(subTitleLabel);
        }

        // 事件扩展
        this.applicationContext.publishEvent(new AfterContentEditorInitEvent(this, vo));

        return success(vo);
    }


    @GetMapping("/types")
    @Operation(summary = "获得内容类型数据")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<List<Map<String, String>>> getContentTypes() {
        List<Map<String, String>> list = this.contentTypes.stream()
                .map(t -> Map.of("id", t.getId(), "name", t.getName()))
                .toList();
        return success(list);
    }

    @GetMapping("/types/{catalogId}")
    @Operation(summary = "获得信息的内容类型数据")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<List<Map<String, String>>> getInfoContentTypes(@PathVariable("catalogId") Long catalogId) {
        if(catalogId == null){
            return error(1_030_404_000,"缺乏栏目ID");
        }
        List<String> allowedTypes = getAllowedContentTypes(catalogId);
        List<Map<String, String>> result = contentTypes.stream()
                .filter(type -> allowedTypes == null || allowedTypes.contains(type.getId()))
                .map(type -> Map.of(
                        "id", type.getId(),
                        "name", type.getName()
                ))
                .toList();
        return success(result);
    }

    private List<String> getAllowedContentTypes(Long catalogId) {
        // 获取当前栏目的配置
        String[] propValue;
        if(IdUtils.validate(catalogId)){
            CmsColumnDO catalog = catalogService.getCatalog(catalogId);
            propValue = ContentTypesProperty.getValue(catalog.getConfigProps());
            if (propValue != null && propValue.length > 0) {
                return Arrays.asList(propValue);
            }
        }
        // 获取当前站点的配置
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        propValue = ContentTypesProperty.getValue(site.getConfigProps());
        return propValue != null && propValue.length > 0 ? Arrays.asList(propValue) : null;
    }


    @PostMapping
    @Operation(summary = "新增内容")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Parameter(name = "contentType", description = "内容类型", required = true)
    public CommonResult<String> createContent(@RequestParam("contentType") String contentType,
                                            HttpServletRequest request) throws IOException {
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        AsyncTask task = this.contentService.addContent(content);
        return success(task.getTaskId());
    }



    @PutMapping
    @Operation(summary = "编辑内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    @Parameter(name = "contentType", description = "内容类型", required = true)
    public CommonResult<String> updateContent(@RequestParam("contentType") String contentType,
                                               HttpServletRequest request) throws IOException {
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        AsyncTask task = this.contentService.saveContent(content);
        return success(task.getTaskId());
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容信息")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<String> deleteContent(@RequestParam("ids") @NotEmpty List<Long> ids) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        String taskId = UUID.randomUUID().toString();
        contentService.deleteContent(taskId, ids, operator);
        return success(taskId);
    }


    @GetMapping("/progress/{taskId}")
    @Operation(summary = "删除内容信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<DeleteProgressVO> deleteContentProgress(@PathVariable("taskId") String taskId) {
        return success(contentService.getDeleteProgress(taskId));
    }


    @GetMapping("/page")
    @Operation(summary = "获得内容信息列表分页")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsContentRespVO>> getContentPage(@Valid CmsContentPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setUserId(userId);
        String contentType = pageReqVO.getContentType();

        if(StringUtils.isEmpty(contentType)){
            List<String> allowedContentTypes = this.getAllowedContentTypes(pageReqVO.getCatalogId());
            if(CollUtil.isNotEmpty(allowedContentTypes) && allowedContentTypes.size() == 1 &&
                    allowedContentTypes.getFirst().equals(QuestionContentType.ID)){
                contentType = QuestionContentType.ID;
            }
        }

        // 处理题目内容分页逻辑
        if(QuestionContentType.ID.equals(contentType)){
            return handleQuestionContentPage(pageReqVO, false);
        }

        // 普通内容分页逻辑
        PageResult<CmsContentDO> pageResult = contentService.getContentPage(pageReqVO);

        List<CmsContentRespVO> list = pageResult.getList().stream().map(CmsContentRespVO::newInstance).toList();
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    private CommonResult<PageResult<CmsContentRespVO>> handleQuestionContentPage(CmsContentPageReqVO pageReqVO, boolean isRecycle) {

        CmsQuestionPageReqVO reqVO = BeanUtils.toBean(pageReqVO, CmsQuestionPageReqVO.class);
        reqVO.setCategoryId(pageReqVO.getCatalogId());
        reqVO.setContent(pageReqVO.getTitle());
        reqVO.setSubjectId(pageReqVO.getSubjectId());
        reqVO.setChapterId(pageReqVO.getChapterId());
        reqVO.setSectionId(pageReqVO.getSectionId());
        reqVO.setPageNo(pageReqVO.getPageNo());
        reqVO.setPageSize(pageReqVO.getPageSize());

        PageResult<CmsQuestionDO> questionPage;
        if(isRecycle){
            questionPage = questionService.getQuestionRecyclePage(reqVO);
        }else{
            questionPage = questionService.getQuestionPage(reqVO);
        }
        //List<Long> contentIds = questionPage.getList().stream().map(CmsQuestionDO::getContentId).toList();
        //
        //if (CollUtil.isEmpty(contentIds)) {
        //    return success(new PageResult<>(Collections.emptyList(), questionPage.getTotal()));
        //}

        //List<CmsContentDO> contents;
        //if(isRecycle){
        //    contents = contentService.getRecycleList(contentIds);
        //}else{
        //    contents = contentService.dao().listByIds(contentIds);
        //}
        //List<CmsContentRespVO> list = BeanUtils.toBean(contents, CmsContentRespVO.class);

        List<CmsQuestionDO> distinctList = questionPage.getList().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(CmsQuestionDO::getContentId, Function.identity(), (a, b) -> a),
                        map -> new ArrayList<>(map.values())
                ));

        List<CmsContentRespVO> list =  new ArrayList<>();
        distinctList.forEach(q -> {
            CmsContentRespVO vo = new CmsContentRespVO()
                    .setId(q.getContentId())
                    .setContentType("question")
                    .setType(q.getType())
                    .setTitle(q.getContent())
                    .setCorrectNum(q.getCorrectNum())
                    .setNum(q.getNum());


            list.add(vo);
        });
        return success(new PageResult<>(list, questionPage.getTotal()));
    }


    @GetMapping("/recycle")
    @Operation(summary = "获得内容回收站列表分页")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsContentRespVO>> getContentRecyclePage(@Valid CmsContentPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        String contentType = pageReqVO.getContentType();

        // 处理题目内容分页逻辑
        if(QuestionContentType.ID.equals(contentType)){
            return handleQuestionContentPage(pageReqVO, true);
        }

        // 普通内容分页逻辑
        PageResult<BCmsContent> pageResult = this.contentService.dao().getBackupMapper().selectPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsContentRespVO.class));
    }


    @PutMapping("/recover")
    @Operation(summary = "还原回收站信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> restoreContent(@RequestBody @NotEmpty List<Long> contentIds){
        Long userId = getLoginUserId();
        contentService.recoverContents(contentIds, userId);
        return success(true);
    }


    @DeleteMapping("/recycle-delete")
    @Operation(summary = "删除回收站内信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteRecycleContent(@RequestBody @NotEmpty List<Long> contentIds){
        contentService.deleteRecycleContents(contentIds);
        return success(true);
    }


    @GetMapping("/export-excel")
    @Operation(summary = "导出内容信息 Excel")
    @PreAuthorize("@ss.hasPermission('cms:content:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportContentExcel(@Valid CmsContentPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsContentDO> list = contentService.getContentPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容信息.xls", "数据", CmsContentRespVO.class,
                BeanUtils.toBean(list, CmsContentRespVO.class));
    }


    @PostMapping("/publish")
    @Operation(summary = "发布内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<String> publish(@Valid @RequestBody PublishContentReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        AsyncTask task = publishService.publishContent(siteId, reqVO.getIds(), reqVO.getTypes(), reqVO.getStatus());
        return success(task.getTaskId());
    }


    @PostMapping("/copy")
    @Operation(summary = "复制内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> copy(@Valid @RequestBody OpContentReqVO reqVO) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        reqVO.setOperator(operator);
        contentService.copy(reqVO);
        return success(true);
    }


    @PostMapping("/move")
    @Operation(summary = "转移内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> move(@Valid @RequestBody OpContentReqVO reqVO) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        reqVO.setOperator(operator);
        contentService.move(reqVO);
        return success(true);
    }

    @PostMapping("/set_top")
    @Operation(summary = "置顶")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> setTop(@Valid @RequestBody OpContentReqVO reqVO) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        reqVO.setOperator(operator);
        contentService.setTop(reqVO);
        return success(true);
    }

    @PostMapping("/cancel_top")
    @Operation(summary = "置顶")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> cancelTop(@Valid @RequestBody OpContentReqVO reqVO) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        reqVO.setOperator(operator);
        contentService.cancelTop(reqVO);
        return success(true);
    }

    //@PostMapping("/sort")
    //@Operation(summary = "内容排序")
    //@PreAuthorize("@ss.hasPermission('cms:content:update')")
    //public CommonResult<Boolean> cancelTop(@Valid @RequestBody SortContentReqVO reqVO) {
    //    Long userId = getLoginUserId();
    //    AdminUserRespDTO operator = adminUserApi.getUser(userId);
    //    reqVO.setOperator(operator);
    //    contentService.sort(reqVO);
    //    return success(true);
    //}

    @GetMapping("/offline")
    @Operation(summary = "下线内容")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> offline(@RequestParam("ids") @NotEmpty List<Long> ids) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        contentService.offline(ids, operator);
        return success(true);
    }

    @GetMapping("/to_publish")
    @Operation(summary = "待发布内容")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> toPublish(@RequestParam("ids") @NotEmpty List<Long> ids) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        contentService.toPublish(ids, operator);
        return success(true);
    }

    @PostMapping("/attr")
    @Operation(summary = "添加内容属性")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> addContentsAttribute(@Valid @RequestBody OpContentReqVO reqVO) {
        this.contentService.dao().listByIds(reqVO.getIds()).forEach(content -> {
            int attributes = ContentAttribute.append(content.getAttributes(), ContentAttribute.bit(reqVO.getAttr()));
            this.contentService.dao()
                    .lambdaUpdate()
                    .set(CmsContentDO::getAttributes, attributes)
                    .eq(CmsContentDO::getId, content.getId())
                    .update();
        });
        return success(true);
    }

    @DeleteMapping("/attr")
    @Operation(summary = "移除内容属性")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> removeContentsAttribute(@Valid @RequestBody OpContentReqVO reqVO) {
        this.contentService.dao().listByIds(reqVO.getIds()).forEach(content -> {
            int attributes = ContentAttribute.remove(content.getAttributes(), ContentAttribute.bit(reqVO.getAttr()));
            this.contentService.dao()
                    .lambdaUpdate()
                    .set(CmsContentDO::getAttributes, attributes)
                    .eq(CmsContentDO::getId, content.getId())
                    .update();
        });
        return success(true);
    }

    @PostMapping("/lock/{contentId}")
    @Operation(summary = "锁定内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    @Parameter(name = "contentId", description = "编号", required = true)
    public CommonResult<String> lock(@PathVariable("contentId") Long contentId) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        this.contentService.lock(contentId, operator.getUsername());
        return success(operator.getUsername());
    }

    @PostMapping("/unlock/{contentId}")
    @Operation(summary = "取消锁定内容")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    @Parameter(name = "contentId", description = "编号", required = true)
    public CommonResult<Boolean> unLock(@PathVariable("contentId") Long contentId) {
        Long userId = getLoginUserId();
        AdminUserRespDTO operator = adminUserApi.getUser(userId);
        this.contentService.unLock(contentId, operator.getUsername());
        return success(true);
    }

    @PostMapping("/batch")
    @Operation(summary = "获得软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<List<CmsQuestionVO>> getQuestionByIds(@RequestBody CmsExamDeleteReqVO reqVO) {
        // 参数校验
        if (CollUtil.isEmpty(reqVO.getIds())) {
            throw new IllegalArgumentException("ID列表不能为空");
        }
        Long siteId = ServletUtils.getCurrentSite();
        // 查询题目信息
        List<CmsQuestionDO> questionList = questionService.getQuestionListByQuery(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .eq(CmsQuestionDO::getSiteId, siteId)
                        .in(CmsQuestionDO::getId, reqVO.getIds())
        );

        // 收集 contentId
        Set<Long> contentIds = questionList.stream().map(CmsQuestionDO::getContentId)
                .collect(Collectors.toSet());

        List<CmsContentDO> contentList = contentService.dao().listByIds(contentIds);
        if (CollUtil.isEmpty(contentList)) {
            return CommonResult.success(Collections.emptyList());
        }

        List<CmsQuestionVO> result = new ArrayList<>(contentList.size());

        for (CmsContentDO content : contentList) {
            Long realContentId = resolveCopyId(content);
            // 查询题目列表（按内容）
            List<CmsQuestionDO> questions = questionService.dao().lambdaQuery()
                    .eq(CmsQuestionDO::getContentId, realContentId)
                    .orderByAsc(CmsQuestionDO::getParentSonOrder)
                    .list();

            CmsQuestionVO vo = CmsQuestionVO.newInstance(content, questions);

            List<CmsClassificationsRespVO> subjectList = questionService.getClassifications(content.getId());
            vo.setClassifications(subjectList);

            result.add(vo);
        }
        return success(result);
    }

    private Long resolveCopyId(CmsContentDO content) {
        return (IdUtils.validate(content.getCopyId()) && ContentCopyType.isMapping(content.getCopyType()))
                ? content.getCopyId()
                : content.getId();
    }
}