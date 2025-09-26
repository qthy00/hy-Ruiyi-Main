package cn.iocoder.yudao.module.activation.controller.admin.code;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeRespVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.service.code.ActivationCodeService;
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

@Tag(name = "管理后台 - 激活码管理")
@RestController
@RequestMapping("/activation/code")
@Validated
public class ActivationCodeController {

    @Resource
    private ActivationCodeService codeService;

    @PostMapping("/create")
    @Operation(summary = "创建激活码主")
    @PreAuthorize("@ss.hasPermission('activation:code:create')")
    public CommonResult<Long> createCode(@Valid @RequestBody ActivationCodeSaveReqVO createReqVO) {
        return success(codeService.createCode(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新激活码主")
    @PreAuthorize("@ss.hasPermission('activation:code:update')")
    public CommonResult<Boolean> updateCode(@Valid @RequestBody ActivationCodeSaveReqVO updateReqVO) {
        codeService.updateCode(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除激活码主")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('activation:code:delete')")
    public CommonResult<Boolean> deleteCode(@RequestParam("id") Long id) {
        codeService.deleteCode(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除激活码主")
                @PreAuthorize("@ss.hasPermission('activation:code:delete')")
    public CommonResult<Boolean> deleteCodeList(@RequestParam("ids") List<Long> ids) {
        codeService.deleteCodeListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得激活码主")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('activation:code:query')")
    public CommonResult<ActivationCodeRespVO> getCode(@RequestParam("id") Long id) {
        ActivationCodeDO code = codeService.getCode(id);
        return success(BeanUtils.toBean(code, ActivationCodeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码主分页")
    @PreAuthorize("@ss.hasPermission('activation:code:query')")
    public CommonResult<PageResult<ActivationCodeRespVO>> getCodePage(@Valid ActivationCodePageReqVO pageReqVO) {
        PageResult<ActivationCodeDO> pageResult = codeService.getCodePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ActivationCodeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出激活码主 Excel")
    @PreAuthorize("@ss.hasPermission('activation:code:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCodeExcel(@Valid ActivationCodePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ActivationCodeDO> list = codeService.getCodePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "激活码主.xls", "数据", ActivationCodeRespVO.class,
                        BeanUtils.toBean(list, ActivationCodeRespVO.class));
    }

}