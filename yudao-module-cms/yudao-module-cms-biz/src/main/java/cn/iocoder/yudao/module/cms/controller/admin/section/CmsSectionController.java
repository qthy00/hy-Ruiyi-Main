package cn.iocoder.yudao.module.cms.controller.admin.section;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import cn.iocoder.yudao.module.cms.service.section.CmsSectionService;
/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 0:56
 **/
@Tag(name = "管理后台 - 章节下的小节")
@RestController
@RequestMapping("/cms/section")
@Validated
public class CmsSectionController {

    @Resource
    private CmsSectionService cmsSectionService;

    @PostMapping("/create")
    @Operation(summary = "创建章节下的小节")
    @PreAuthorize("@ss.hasPermission('cms:column-section:create')")
    public CommonResult<Long> createSection(@Valid @RequestBody CmsSectionSaveReqVO createReqVO) {
        return success(cmsSectionService.createSection(createReqVO));
    }

    @PostMapping("/create-batch")
    @Operation(summary = "批量创建章节下的小节")
    @PreAuthorize("@ss.hasPermission('cms:column-section:create')")
    public CommonResult<Boolean> createSectionBatch(@Valid @RequestBody List<CmsSectionSaveReqVO> createReqVO) {
        return success(cmsSectionService.createSectionBatch(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新章节下的小节")
    @PreAuthorize("@ss.hasPermission('cms:column-section:update')")
    public CommonResult<Boolean> updateSection(@Valid @RequestBody CmsSectionSaveReqVO updateReqVO) {
        cmsSectionService.updateSection(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除章节下的小节")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-section:delete')")
    public CommonResult<Boolean> deleteSection(@RequestParam("id") Long id) {
        cmsSectionService.deleteSection(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得章节下的小节")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-section:query')")
    public CommonResult<CmsSectionRespVO> getColumnSection(@RequestParam("id") Long id) {
        CmsSectionDO columnSection = cmsSectionService.getColumnSection(id);
        return success(BeanUtils.toBean(columnSection, CmsSectionRespVO.class));
    }


}