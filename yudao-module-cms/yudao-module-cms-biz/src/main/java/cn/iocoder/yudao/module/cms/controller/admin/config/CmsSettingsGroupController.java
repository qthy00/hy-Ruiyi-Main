package cn.iocoder.yudao.module.cms.controller.admin.config;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDO;
import cn.iocoder.yudao.module.cms.service.config.CmsSettingsGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:43
 **/
@Tag(name = "管理后台 - 组合数据")
@RestController
@RequestMapping("/cms/settings-group")
@Validated
public class CmsSettingsGroupController {

    @Resource
    private CmsSettingsGroupService settingsGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建组合数据")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:create')")
    public CommonResult<Long> createSettingsGroup(@Valid @RequestBody CmsSettingsGroupSaveReqVO createReqVO) {
        return success(settingsGroupService.createSettingsGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新组合数据")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:update')")
    public CommonResult<Boolean> updateSettingsGroup(@Valid @RequestBody CmsSettingsGroupSaveReqVO updateReqVO) {
        settingsGroupService.updateSettingsGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除组合数据")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:delete')")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteSettingsGroup(@RequestParam("id") Long id) {
        settingsGroupService.deleteSettingsGroup(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得组合数据")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:query')")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsSettingsGroupRespVO> getSettingsGroup(@RequestParam("id") Long id) {
        CmsSettingsGroupRespVO settingsGroup = settingsGroupService.getSettingsGroup(id);
        return success(settingsGroup);
    }

    @GetMapping("/page")
    @Operation(summary = "获得组合数据分页")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:query')")
    public CommonResult<PageResult<CmsSettingsGroupRespVO>> getSettingsGroupPage(@Valid CmsSettingsGroupPageReqVO pageReqVO) {
        PageResult<CmsSettingsGroupDO> pageResult = settingsGroupService.getSettingsGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSettingsGroupRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出组合数据 Excel")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSettingsGroupExcel(@Valid CmsSettingsGroupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsSettingsGroupDO> list = settingsGroupService.getSettingsGroupPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "组合数据.xls", "数据", CmsSettingsGroupRespVO.class,
                        BeanUtils.toBean(list, CmsSettingsGroupRespVO.class));
    }

    @GetMapping("/header")
    @Operation(summary = "获得组合数据的表格头部信息")
    @PreAuthorize("@ss.hasPermission('cms:settings-group:query')")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<List<CmsSettingsGroupHeaderVO>> getSettingsGroupListHeader(@RequestParam("id") Long id) {
        List<CmsSettingsGroupHeaderVO> headerVOS = settingsGroupService.getSettingsGroupHeader(id);
        return success(headerVOS);
    }

}