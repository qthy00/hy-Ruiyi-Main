package cn.iocoder.yudao.module.cms.controller.admin.advertisement;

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

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;

@Tag(name = "管理后台 - 广告")
@RestController
@RequestMapping("/cms/advertisement")
@Validated
public class CmsAdvertisementController {

    @Resource
    private CmsAdvertisementService advertisementService;

    @PostMapping("/create")
    @Operation(summary = "创建广告")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:create')")
    public CommonResult<Long> createAdvertisement(@Valid @RequestBody CmsAdvertisementSaveReqVO createReqVO) {
        return success(advertisementService.createAdvertisement(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新广告")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:update')")
    public CommonResult<Boolean> updateAdvertisement(@Valid @RequestBody CmsAdvertisementSaveReqVO updateReqVO) {
        advertisementService.updateAdvertisement(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除广告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:advertisement:delete')")
    public CommonResult<Boolean> deleteAdvertisement(@RequestParam("id") Long id) {
        advertisementService.deleteAdvertisement(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得广告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:query')")
    public CommonResult<CmsAdvertisementRespVO> getAdvertisement(@RequestParam("id") Long id) {
        CmsAdvertisementDO advertisement = advertisementService.getAdvertisement(id);
        return success(BeanUtils.toBean(advertisement, CmsAdvertisementRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得广告分页")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:query')")
    public CommonResult<PageResult<CmsAdvertisementRespVO>> getAdvertisementPage(@Valid CmsAdvertisementPageReqVO pageReqVO) {
        PageResult<CmsAdvertisementDO> pageResult = advertisementService.getAdvertisementPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsAdvertisementRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出广告 Excel")
    @PreAuthorize("@ss.hasPermission('cms:advertisement:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAdvertisementExcel(@Valid CmsAdvertisementPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsAdvertisementDO> list = advertisementService.getAdvertisementPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "广告.xls", "数据", CmsAdvertisementRespVO.class,
                        BeanUtils.toBean(list, CmsAdvertisementRespVO.class));
    }

}