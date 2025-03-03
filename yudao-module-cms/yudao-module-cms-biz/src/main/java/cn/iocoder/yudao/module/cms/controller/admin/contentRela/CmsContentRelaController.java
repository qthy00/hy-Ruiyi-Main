package cn.iocoder.yudao.module.cms.controller.admin.contentRela;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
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

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.service.contentRela.CmsContentRelaService;

@Tag(name = "管理后台 - 相关内容")
@RestController
@RequestMapping("/cms/content-rela")
@Validated
public class CmsContentRelaController {

    @Resource
    private CmsContentRelaService contentRelaService;

    @PostMapping("/create")
    @Operation(summary = "创建相关内容")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:create')")
    public CommonResult<Long> createContentRela(@Valid @RequestBody CmsContentRelaSaveReqVO createReqVO) {
        return success(contentRelaService.createContentRela(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新相关内容")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:update')")
    public CommonResult<Boolean> updateContentRela(@Valid @RequestBody CmsContentRelaSaveReqVO updateReqVO) {
        contentRelaService.updateContentRela(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除相关内容")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content-rela:delete')")
    public CommonResult<Boolean> deleteContentRela(@RequestParam("id") Long id) {
        contentRelaService.deleteContentRela(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得相关内容")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:query')")
    public CommonResult<CmsContentRelaRespVO> getContentRela(@RequestParam("id") Long id) {
        CmsContentRelaDO contentRela = contentRelaService.getContentRela(id);
        return success(BeanUtils.toBean(contentRela, CmsContentRelaRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得相关内容分页")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:query')")
    public CommonResult<PageResult<CmsContentRelaRespVO>> getContentRelaPage(@Valid CmsContentRelaPageReqVO pageReqVO) {
        PageResult<CmsContentRelaDO> pageResult = contentRelaService.getContentRelaPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsContentRelaRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出相关内容 Excel")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportContentRelaExcel(@Valid CmsContentRelaPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsContentRelaDO> list = contentRelaService.getContentRelaPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "相关内容.xls", "数据", CmsContentRelaRespVO.class,
                        BeanUtils.toBean(list, CmsContentRelaRespVO.class));
    }

}