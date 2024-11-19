package cn.iocoder.yudao.module.cms.controller.admin.subject;

import cn.hutool.log.Log;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnSubjectMapper;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:15
 **/
@Tag(name = "管理后台 - 科目管理")
@RestController
@RequestMapping("/cms/subject")
@Validated
public class CmsSubjectController {

    @Resource
    private CmsSubjectService cmsSubjectService;


    @GetMapping("/tree")
    @Operation(summary = "获得科目树，科目-章节-小节级联")
    @Parameter(name = "id", description = "栏目ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    public CommonResult<List<CmsSubjectTreeVO>> getSubjectTree(@RequestParam("id") Long id) {
        return success(cmsSubjectService.getSubjectTree(id));
    }


    @PostMapping("/addClassifications")
    @Operation(summary = "创建科目")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:create')")
    public CommonResult<CmsSubjectTreeSaveRespVO> addClassifications(@Valid @RequestBody CmsSubjectTreeSaveVO createReqVO) {
        return success(cmsSubjectService.addClassifications(createReqVO));
    }


    @PostMapping("/createWithChapters")
    @Operation(summary = "创建科目（包含章节小节信息）")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:create')")
    public CommonResult<Boolean> createWithChapters(@Valid @RequestBody CmsSubjectWithChapterVO createReqVO) {
        return success(cmsSubjectService.createWithChapters(createReqVO));
    }


    @PostMapping("/create")
    @Operation(summary = "创建科目")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:create')")
    public CommonResult<Long> createSubjects(@Valid @RequestBody CmsSubjectSaveReqVO createReqVO) {
        return success(cmsSubjectService.createSubjects(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新科目")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:update')")
    public CommonResult<Boolean> updateSubjects(@Valid @RequestBody CmsSubjectWithChapterVO updateReqVO) {
        cmsSubjectService.updateSubjects(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新科目")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:update')")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody CmsSubjectSaveReqVO updateReqVO) {
        cmsSubjectService.updateStatus(updateReqVO.getId(), updateReqVO.getIsDefault());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除科目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:delete')")
    public CommonResult<Boolean> deleteSubjects(@RequestParam("id") Long id, @RequestParam("cateId") Long cateId ) {
        cmsSubjectService.deleteSubjects(id, cateId);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得科目")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    public CommonResult<CmsSubjectRespVO> getTags(@RequestParam("id") Long id) {
        CmsSubjectDO tags = cmsSubjectService.getSubjects(id);
        CmsSubjectRespVO respVO = BeanUtils.toBean(tags, CmsSubjectRespVO.class);
        respVO.setAssociatedCateTags(cmsSubjectService.selectAssociatedCate(id));
        respVO.setInfo(JsonUtils.parseObject(tags.getProperties(), CmsSubjectWithChapterVO.SubjectInfo.class));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得科目分页")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    public CommonResult<List<CmsSubjectRespVO>> getSubjectListByCateId(@Valid CmsSubjectReqVO reqVO) {
        List<CmsSubjectRespVO> respVO = cmsSubjectService.getSubjectListByCateId(reqVO);
        return success(respVO);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得所有科目列表简单信息")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    @Parameter(name = "siteId", description = "所属站点")
    public CommonResult<List<CmsSubjectSimpleRespVO>> getSubjectsList(@RequestParam("siteId") Long siteId) {
        List<CmsSubjectSimpleRespVO> respVO = cmsSubjectService.getSubjectsList(siteId);
        return success(respVO);
    }

    @GetMapping("/list")
    @Operation(summary = "获得所有科目列表简单信息")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    @Parameter(name = "siteId", description = "所属站点")
    public CommonResult<List<CmsSubjectTreeVO>> getSubjectGroupByCategory(@RequestParam("siteId") Long siteId) {
        return success(cmsSubjectService.getSubjectGroupByCategory(siteId));
    }




}