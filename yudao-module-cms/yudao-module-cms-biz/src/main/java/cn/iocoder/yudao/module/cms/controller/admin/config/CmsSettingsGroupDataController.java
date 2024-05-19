package cn.iocoder.yudao.module.cms.controller.admin.config;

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

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDataDO;
import cn.iocoder.yudao.module.cms.service.config.CmsSettingsGroupDataService;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:52
 **/
@Tag(name = "管理后台 - 组合数据详情")
@RestController
@RequestMapping("/cms/settings-group-data")
@Validated
public class CmsSettingsGroupDataController {

    @Resource
    private CmsSettingsGroupDataService settingsGroupDataService;

    @PostMapping("/create")
    @Operation(summary = "创建组合数据详情")
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:create')")
    public CommonResult<Long> createSettingsGroupData(@Valid @RequestBody CmsSettingsGroupDataSaveReqVO createReqVO) {
        return success(settingsGroupDataService.createSettingsGroupData(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新组合数据详情")
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:update')")
    public CommonResult<Boolean> updateSettingsGroupData(@Valid @RequestBody CmsSettingsGroupDataSaveReqVO updateReqVO) {
        settingsGroupDataService.updateSettingsGroupData(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除组合数据详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:delete')")
    public CommonResult<Boolean> deleteSettingsGroupData(@RequestParam("id") Long id) {
        settingsGroupDataService.deleteSettingsGroupData(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得组合数据详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:query')")
    public CommonResult<CmsSettingsGroupDataRespVO> getSettingsGroupData(@RequestParam("id") Long id) {
        CmsSettingsGroupDataDO settingsGroupData = settingsGroupDataService.getSettingsGroupData(id);
        return success(BeanUtils.toBean(settingsGroupData, CmsSettingsGroupDataRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得组合数据详情分页")
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:query')")
    public CommonResult<PageResult<CmsSettingsGroupDataRespVO>> getSettingsGroupDataPage(@Valid CmsSettingsGroupDataPageReqVO pageReqVO) {
        PageResult<CmsSettingsGroupDataDO> pageResult = settingsGroupDataService.getSettingsGroupDataPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSettingsGroupDataRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出组合数据详情 Excel")
    @PreAuthorize("@ss.hasPermission('cms:settings-group-data:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSettingsGroupDataExcel(@Valid CmsSettingsGroupDataPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsSettingsGroupDataDO> list = settingsGroupDataService.getSettingsGroupDataPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "组合数据详情.xls", "数据", CmsSettingsGroupDataRespVO.class,
                        BeanUtils.toBean(list, CmsSettingsGroupDataRespVO.class));
    }

}