package cn.iocoder.yudao.module.cms.controller.admin.infozone;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.infozone.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infozone.InfoZoneDO;
import cn.iocoder.yudao.module.cms.service.infozone.InfoZoneService;

@Tag(name = "管理后台 - 专区管理")
@RestController
@RequestMapping("/cms/info-zone")
@Validated
public class InfoZoneController {

    @Resource
    private InfoZoneService infoZoneService;

    @PostMapping("/create")
    @Operation(summary = "创建专区管理")
    @PreAuthorize("@ss.hasPermission('cms:info-zone:create')")
    public CommonResult<Long> createInfoZone(@Valid @RequestBody InfoZoneSaveReqVO createReqVO) {
        return success(infoZoneService.createInfoZone(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新专区管理")
    @PreAuthorize("@ss.hasPermission('cms:info-zone:update')")
    public CommonResult<Boolean> updateInfoZone(@Valid @RequestBody InfoZoneSaveReqVO updateReqVO) {
        infoZoneService.updateInfoZone(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除专区管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-zone:delete')")
    public CommonResult<Boolean> deleteInfoZone(@RequestParam("id") Long id) {
        infoZoneService.deleteInfoZone(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得专区管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:info-zone:query')")
    public CommonResult<InfoZoneRespVO> getInfoZone(@RequestParam("id") Long id) {
        InfoZoneDO infoZone = infoZoneService.getInfoZone(id);
        return success(BeanUtils.toBean(infoZone, InfoZoneRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得专区管理分页")
    @PreAuthorize("@ss.hasPermission('cms:info-zone:query')")
    public CommonResult<PageResult<InfoZoneRespVO>> getInfoZonePage(@Valid InfoZonePageReqVO pageReqVO) {
        PageResult<InfoZoneDO> pageResult = infoZoneService.getInfoZonePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InfoZoneRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出专区管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:info-zone:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportInfoZoneExcel(@Valid InfoZonePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<InfoZoneDO> list = infoZoneService.getInfoZonePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "专区管理.xls", "数据", InfoZoneRespVO.class,
                        BeanUtils.toBean(list, InfoZoneRespVO.class));
    }

}