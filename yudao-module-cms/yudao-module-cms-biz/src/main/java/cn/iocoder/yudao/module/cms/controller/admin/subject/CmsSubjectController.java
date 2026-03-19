package cn.iocoder.yudao.module.cms.controller.admin.subject;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:15
 **/
@Tag(name = "管理后台 - 科目管理")
@RestController
@RequestMapping("/cms/subject")
@Validated
@RequiredArgsConstructor
public class CmsSubjectController {

    private final CmsSubjectService cmsSubjectService;

    private final CmsColumnService cmsColumnService;


    @GetMapping("/tree")
    @Operation(summary = "获得科目树，科目-章节-小节级联")
    @Parameter(name = "id", description = "栏目ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-subject:query')")
    public CommonResult<List<CmsSubjectTreeVO>> getSubjectTree(@RequestParam("id") Long id) {
        return success(cmsSubjectService.getSubjectTree(id));
    }


    @PostMapping("/create")
    @Operation(summary = "创建科目（包含章节小节信息）")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:create')")
    public CommonResult<Boolean> createWithChapters(@Valid @RequestBody CmsSubjectWithChapterVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(cmsSubjectService.createWithChapters(createReqVO));
    }


    @PutMapping("/update")
    @Operation(summary = "更新科目")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:update')")
    public CommonResult<Boolean> updateSubjects(@Valid @RequestBody CmsSubjectWithChapterVO updateReqVO) {
        cmsSubjectService.updateSubjects(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新科目")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:update')")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody CmsSubjectSaveReqVO updateReqVO) {
        cmsSubjectService.updateStatus(updateReqVO.getId(), updateReqVO.getIsDefault());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除科目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-subject:delete')")
    public CommonResult<Boolean> deleteSubjects(@RequestParam("id") Long id) {
        cmsSubjectService.deleteSubjects(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得科目")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:query')")
    public CommonResult<CmsSubjectRespVO> getSubject(@RequestParam("id") Long id) {
        CmsSubjectDO subject = cmsSubjectService.getSubjects(id);
        CmsSubjectRespVO respVO = BeanUtils.toBean(subject, CmsSubjectRespVO.class);
        List<CmsColumnDO> list = cmsColumnService.selectListByQuery(
                new LambdaQueryWrapperX<CmsColumnDO>()
                        .in(CmsColumnDO::getId, subject.getCategoryIds())
        );
        respVO.setAssociatedCateTags(BeanUtils.toBean(list, CmsSubjectTreeVO.class));
        return success(respVO);
    }

    @GetMapping("/list")
    @Operation(summary = "获得科目列表")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:query')")
    public CommonResult<List<CmsSubjectRespVO>> getSubjectListByCateId(@Valid CmsSubjectReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        List<CmsSubjectRespVO> respVO = cmsSubjectService.getSubjectListByCateId(reqVO);
        return success(respVO);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得所有科目列表简单信息")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:query')")
    @Parameter(name = "siteId", description = "所属站点")
    public CommonResult<List<CmsSubjectSimpleRespVO>> getSubjectsList(@RequestParam("siteId") Long siteId) {
        List<CmsSubjectSimpleRespVO> respVO = cmsSubjectService.getSubjectsList(siteId);
        return success(respVO);
    }


    @PostMapping("/move")
    @Operation(summary = "移动科目到其他栏目下")
    @PreAuthorize("@ss.hasPermission('cms:column-subject:update')")
    public CommonResult<Boolean> createColumnSubjectAss(@RequestBody CmsSubjectMoveReqVO reqVO) {
        cmsSubjectService.moveSubject(reqVO);
        return success(true);
    }

}