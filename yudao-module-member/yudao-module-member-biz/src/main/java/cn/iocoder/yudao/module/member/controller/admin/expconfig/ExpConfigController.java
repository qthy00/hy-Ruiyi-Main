package cn.iocoder.yudao.module.member.controller.admin.expconfig;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigRespVO;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import cn.iocoder.yudao.module.member.service.expconfig.ExpConfigService;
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

@Tag(name = "管理后台 - 指定行为，获取奖励配置表")
@RestController
@RequestMapping("/member/exp-config")
@Validated
public class ExpConfigController {

    @Resource
    private ExpConfigService expConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建指定行为，获取奖励配置表")
    @PreAuthorize("@ss.hasPermission('member:exp-config:create')")
    public CommonResult<Long> createExpConfig(@Valid @RequestBody ExpConfigSaveReqVO createReqVO) {
        return success(expConfigService.createExpConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新指定行为，获取奖励配置表")
    @PreAuthorize("@ss.hasPermission('member:exp-config:update')")
    public CommonResult<Boolean> updateExpConfig(@Valid @RequestBody ExpConfigSaveReqVO updateReqVO) {
        expConfigService.updateExpConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除指定行为，获取奖励配置表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:exp-config:delete')")
    public CommonResult<Boolean> deleteExpConfig(@RequestParam("id") Long id) {
        expConfigService.deleteExpConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得指定行为，获取奖励配置表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:exp-config:query')")
    public CommonResult<ExpConfigRespVO> getExpConfig(@RequestParam("id") Long id) {
        ExpConfigDO expConfig = expConfigService.getExpConfig(id);
        return success(BeanUtils.toBean(expConfig, ExpConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得指定行为，获取奖励配置表分页")
    @PreAuthorize("@ss.hasPermission('member:exp-config:query')")
    public CommonResult<PageResult<ExpConfigRespVO>> getExpConfigPage(@Valid ExpConfigPageReqVO pageReqVO) {
        PageResult<ExpConfigDO> pageResult = expConfigService.getExpConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ExpConfigRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出指定行为，获取奖励配置表 Excel")
    @PreAuthorize("@ss.hasPermission('member:exp-config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExpConfigExcel(@Valid ExpConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ExpConfigDO> list = expConfigService.getExpConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "指定行为，获取奖励配置表.xls", "数据", ExpConfigRespVO.class,
                        BeanUtils.toBean(list, ExpConfigRespVO.class));
    }

}