package cn.iocoder.yudao.module.cms.controller.admin.faq;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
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

import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.faq.CmsFaqDO;
import cn.iocoder.yudao.module.cms.service.faq.CmsFaqService;

@Tag(name = "管理后台 - 常见问题")
@RestController
@RequestMapping("/cms/faq")
@Validated
public class CmsFaqController {

    @Resource
    private CmsFaqService faqService;

    @PostMapping("/create")
    @Operation(summary = "创建常见问题")
    @PreAuthorize("@ss.hasPermission('cms:faq:create')")
    public CommonResult<Long> createFaq(@Valid @RequestBody CmsFaqSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(faqService.createFaq(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新常见问题")
    @PreAuthorize("@ss.hasPermission('cms:faq:update')")
    public CommonResult<Boolean> updateFaq(@Valid @RequestBody CmsFaqSaveReqVO updateReqVO) {
        faqService.updateFaq(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除常见问题")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:faq:delete')")
    public CommonResult<Boolean> deleteFaq(@RequestParam("id") Long id) {
        faqService.deleteFaq(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得常见问题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:faq:query')")
    public CommonResult<CmsFaqRespVO> getFaq(@RequestParam("id") Long id) {
        CmsFaqDO faq = faqService.getFaq(id);
        return success(BeanUtils.toBean(faq, CmsFaqRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得常见问题分页")
    @PreAuthorize("@ss.hasPermission('cms:faq:query')")
    public CommonResult<PageResult<CmsFaqRespVO>> getFaqPage(@Valid CmsFaqPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsFaqDO> pageResult = faqService.getFaqPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsFaqRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出常见问题 Excel")
    @PreAuthorize("@ss.hasPermission('cms:faq:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFaqExcel(@Valid CmsFaqPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        List<CmsFaqDO> list = faqService.getFaqPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "常见问题.xls", "数据", CmsFaqRespVO.class,
                        BeanUtils.toBean(list, CmsFaqRespVO.class));
    }

}