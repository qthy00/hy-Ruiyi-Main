package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked.CmsExamQuestionUncheckedService;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.K;
import org.checkerframework.checker.units.qual.N;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.COLUMN_IS_NOT_SELECTED;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 21:21
 **/
@Tag(name = "管理后台 - 软件类资讯表 - 正常信息")
@RestController
@RequestMapping("/cms/content")
@Validated
public class CmsContentController {

    @Resource
    private CmsContentService cmsContentService;
    @Resource
    private CmsExamQuestionUncheckedService cmsQuestionUncheckedService;

    @PostMapping("/create")
    @Operation(summary = "创建信息")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<Boolean> createQuestion(@Valid @RequestBody CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException {
        boolean isPatternBatch = createReqVO.getPattern().equals(8);
        if (isPatternBatch) {
            cmsContentService.createQuestionBatch(createReqVO);
        } else {
            cmsContentService.createQuestion(createReqVO);
        }
        return success(true);
    }

    @PostMapping("/checked")
    @Operation(summary = "审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Boolean> createQuestionFromUncheck(@Valid @RequestBody CmsQuestionSaveReqVO createReqVO) throws IllegalAccessException {
        boolean isPatternBatch = createReqVO.getPattern().equals(8);
        Long id = createReqVO.getId();
        if (isPatternBatch) {
            cmsContentService.createQuestionBatch(createReqVO.setId(null));

            if (CollUtil.isNotEmpty(createReqVO.getQuestionList())) {
                createReqVO.getQuestionList().stream()
                        .map(question -> BeanUtils.toBean(question, CmsQuestionSaveReqVO.class))
                        .forEach(vo -> {
                            vo.setTableName(createReqVO.getTableName());
                            cmsQuestionUncheckedService.archiveQuestion(vo, true);
                        });
            }
        } else {
            cmsContentService.createQuestion(createReqVO.setId(null));
            cmsQuestionUncheckedService.archiveQuestion(createReqVO.setId(id), true);
        }
        return success(true);
    }

    @PostMapping("/batch-checked")
    @Operation(summary = "批量审核题目")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Boolean> createQuestionFromUncheckBatch(@Valid @RequestBody CmsQuestionSaveReqVO reqVO) {
        cmsContentService.batchCheckQuestion(reqVO);
        return success(true);
    }


    @PutMapping("/update")
    @Operation(summary = "更新信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestion(@Valid @RequestBody CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        cmsContentService.updateQuestion(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-checked")
    @Operation(summary = "合并信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestionDuplication(@Valid @RequestBody CmsQuestionSaveReqVO updateReqVO) throws IllegalAccessException {
        cmsContentService.updateQuestionDuplication(updateReqVO);
        return success(true);
    }

    @PutMapping("/non-duplication")
    @Operation(summary = "标记题目为不重复")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateQuestionNonDuplicate(@RequestBody CmsContentDeleteReqVO reqVO) {
        cmsContentService.updateDuplicationStatus(reqVO.getIds());
        return success(true);
    }



    @PutMapping("/restore")
    @Operation(summary = "还原回收站信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> restoreContent(@Valid @RequestBody CmsContentDeleteReqVO updateReqVO) throws IllegalAccessException {
        cmsContentService.restoreContent(updateReqVO);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteContent(@RequestBody CmsContentDeleteReqVO deleteReqVO) {
        cmsContentService.deleteContent(deleteReqVO);
        return success(true);
    }

    @DeleteMapping("/recycle-delete")
    @Operation(summary = "删除回收站内信息")
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteRecycleContent(@RequestBody CmsContentDeleteReqVO deleteReqVO) {
        cmsContentService.deleteRecycleContent(deleteReqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得软件类资讯表 - 正常信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "tableName", description = "表名", required = true)
    @Parameter(name = "siteId", description = "站点ID", required = true)
    @Parameter(name = "pattern", description = "题目类型")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<Object> getInfoNewsSoftPublish(@RequestParam("id") Long id,
                                                       @RequestParam("tableName") String tableName,
                                                       @RequestParam("siteId") Long siteId,
                                                       @RequestParam(value = "pattern", required = false) Integer pattern) {
        //获取基本信息
        CmsContentDO contentDO = cmsContentService.getContentDetail(id, tableName);
        //获取标签栏目关联信息
        List<CmsClassificationsRespVO> classifications = cmsContentService.getClassifications(id, tableName, siteId);
        if ("exam".equals(tableName)) {
            CmsExamContentRespVO respVO;
            if (pattern != null && pattern == 8) {
                respVO = cmsContentService.getQuestionBatch(contentDO);
            } else {
                respVO = BeanUtils.toBean(contentDO, CmsExamContentRespVO.class);
            }
            respVO.setClassifications(classifications);
            return success(respVO);
        } else {
            return success(BeanUtils.toBean(contentDO, CmsContentRespVO.class));
        }
    }


    @PostMapping("/batch")
    @Operation(summary = "获得软件类资讯表 - 正常信息")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<List<CmsExamContentRespVO>> getQuestionByIds(@RequestBody CmsContentDeleteReqVO reqVO) {
        // 参数校验
        if (reqVO.getIds() == null || reqVO.getIds().isEmpty()) {
            throw new IllegalArgumentException("ID列表不能为空");
        }
        String tableName = "exam";
        Long siteId = 4L;
        //获取基本信息
        List<CmsContentDO> contentDO = cmsContentService.getQuestionByIds(reqVO.getIds(),tableName);

        List<CmsExamContentRespVO> result = new ArrayList<>();
        for (CmsContentDO content : contentDO) {
            //获取标签栏目关联信息
            List<CmsClassificationsRespVO> classifications = cmsContentService.getClassifications(content.getId(), tableName, siteId);
            CmsExamContentRespVO respVO;
            if (content.getPattern() == 8) {
                respVO = cmsContentService.getQuestionBatch(content);
            } else {
                respVO = BeanUtils.toBean(content, CmsExamContentRespVO.class);
            }
            respVO.setClassifications(classifications);
            result.add(respVO);
        }
        return success(result);
    }


    @GetMapping("/page")
    @Operation(summary = "获得信息列表")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<?>> getContentPage(@Valid CmsContentPageReqVO pageReqVO) {
        PageResult<CmsContentDO> pageResult = cmsContentService.getContentPage(pageReqVO);
        PageResult<?> result = null;
        if ("exam".equals(pageReqVO.getTableName())) {
            result = BeanUtils.toBean(pageResult, CmsExamContentPageReqVO.class);
        } else {
            result = BeanUtils.toBean(pageResult, CmsContentRespVO.class);
        }
        return success(result);
    }

    @GetMapping("/recycle")
    @Operation(summary = "获得回收站信息列表")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<?>> getRecycleContent(@Valid CmsContentPageReqVO pageReqVO) {
        PageResult<CmsContentDO> pageResult = cmsContentService.getRecycleContent(pageReqVO);
        PageResult<?> result = null;
        if ("exam".equals(pageReqVO.getTableName())) {
            result = BeanUtils.toBean(pageResult, CmsExamContentPageReqVO.class);
        } else {
            result = BeanUtils.toBean(pageResult, CmsContentRespVO.class);
        }
        return success(result);
    }

    @GetMapping("/list-by-title")
    @Operation(summary = "根据标题查询获取信息分类列表")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsExamContentListReqVO>> getContentListByTitle(@Valid CmsContentPageReqVO pageReqVO) {
        PageResult<CmsContentDO> pageResult = cmsContentService.getContentPage(pageReqVO);
        PageResult<CmsExamContentListReqVO> result = BeanUtils.toBean(pageResult, CmsExamContentListReqVO.class);
        return success(result);
    }







    //@GetMapping("/check-tags")
    //@Operation(summary = "清理不存在的分配关系")
    //@PreAuthorize("@ss.hasPermission('cms:content:query')")
    //public CommonResult<Boolean> checkTags() {
    //    cmsContentService.checkTags();
    //    return success(true);
    //}




    //@GetMapping("/export-excel")
    //@Operation(summary = "导出软件类资讯表 - 正常信息 Excel")
    //@PreAuthorize("@ss.hasPermission('cms:content:export')")
    //@ApiAccessLog(operateType = EXPORT)
    //public void exportInfoNewsSoftPublishExcel(@Valid CmsContentPageReqVO pageReqVO,
    //          HttpServletResponse response) throws IOException {
    //    pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
    //    List<CmsContentDO> list = cmsContentService.getInfoNewsSoftPublishPage(pageReqVO).getList();
    //    // 导出 Excel
    //    ExcelUtils.write(response, "软件类资讯表 - 正常信息.xls", "数据", CmsContentRespVO.class,
    //                    BeanUtils.toBean(list, CmsContentRespVO.class));
    //}

}