package cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu;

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

import cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu.InfoHardwareCpuDO;
import cn.iocoder.yudao.module.cms.service.infohardwarecpu.InfoHardwareCpuService;

@Tag(name = "管理后台 - CPU信息")
@RestController
@RequestMapping("/cms/info-hardware-cpu")
@Validated
public class InfoHardwareCpuController {

    @Resource
    private InfoHardwareCpuService infoHardwareCpuService;

    @PostMapping("/create")
    @Operation(summary = "创建CPU信息")
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:create')")
    public CommonResult<Integer> createInfoHardwareCpu(@Valid @RequestBody InfoHardwareCpuSaveReqVO createReqVO) {
        return success(infoHardwareCpuService.createInfoHardwareCpu(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新CPU信息")
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:update')")
    public CommonResult<Boolean> updateInfoHardwareCpu(@Valid @RequestBody InfoHardwareCpuSaveReqVO updateReqVO) {
        infoHardwareCpuService.updateInfoHardwareCpu(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除CPU信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:delete')")
    public CommonResult<Boolean> deleteInfoHardwareCpu(@RequestParam("id") Integer id) {
        infoHardwareCpuService.deleteInfoHardwareCpu(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得CPU信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:query')")
    public CommonResult<InfoHardwareCpuRespVO> getInfoHardwareCpu(@RequestParam("id") Integer id) {
        return success(infoHardwareCpuService.getInfoHardwareCpu(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得CPU信息分页")
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:query')")
    public CommonResult<PageResult<InfoHardwareCpuRespVO>> getInfoHardwareCpuPage(@Valid InfoHardwareCpuPageReqVO pageReqVO) {
        PageResult<InfoHardwareCpuDO> pageResult = infoHardwareCpuService.getInfoHardwareCpuPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InfoHardwareCpuRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出CPU信息 Excel")
    @PreAuthorize("@ss.hasPermission('cms:info-hardware-cpu:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportInfoHardwareCpuExcel(@Valid InfoHardwareCpuPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<InfoHardwareCpuDO> list = infoHardwareCpuService.getInfoHardwareCpuPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "CPU信息.xls", "数据", InfoHardwareCpuRespVO.class,
                        BeanUtils.toBean(list, InfoHardwareCpuRespVO.class));
    }

}