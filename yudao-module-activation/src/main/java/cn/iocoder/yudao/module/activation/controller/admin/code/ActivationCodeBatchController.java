package cn.iocoder.yudao.module.activation.controller.admin.code;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchCreateRespVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchPageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchRespVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeBatchDO;
import cn.iocoder.yudao.module.activation.service.code.ActivationCodeBatchService;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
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
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.USER_IS_DISABLE;

@Tag(name = "管理后台 - 激活码批次管理")
@RestController
@RequestMapping("/activation/code-batch")
@Validated
public class ActivationCodeBatchController {

    @Resource
    private ActivationCodeBatchService codeBatchService;

    @Resource
    private AdminUserService adminUserService;

    @PostMapping("/create")
    @Operation(summary = "创建激活码批次")
    @PreAuthorize("@ss.hasPermission('activation:code-batch:create')")
    public CommonResult<ActivationCodeBatchCreateRespVO> createCodeBatch(@Valid @RequestBody ActivationCodeBatchSaveReqVO reqVO) {
        // 1. 校验商户状态（必须为正常）
        Long userId = getLoginUserId();
        AdminUserDO user = adminUserService.getUser(userId);
        if (CommonStatusEnum.DISABLE.getStatus().equals(user.getStatus())) {
            return error(USER_IS_DISABLE, user.getNickname());
        }

        // 2. 创建激活码
        return success(codeBatchService.createCodeBatch(reqVO, userId));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除激活码批次")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('activation:code-batch:delete')")
    public CommonResult<Boolean> deleteCodeBatch(@RequestParam("id") Long id) {
        codeBatchService.deleteCodeBatch(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除激活码批次")
                @PreAuthorize("@ss.hasPermission('activation:code-batch:delete')")
    public CommonResult<Boolean> deleteCodeBatchList(@RequestParam("ids") List<Long> ids) {
        codeBatchService.deleteCodeBatchListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得激活码批次")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('activation:code-batch:query')")
    public CommonResult<ActivationCodeBatchRespVO> getCodeBatch(@RequestParam("id") Long id) {
        ActivationCodeBatchDO codeBatch = codeBatchService.getCodeBatch(id);
        return success(BeanUtils.toBean(codeBatch, ActivationCodeBatchRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码批次分页")
    @PreAuthorize("@ss.hasPermission('activation:code-batch:query')")
    public CommonResult<PageResult<ActivationCodeBatchRespVO>> getCodeBatchPage(@Valid ActivationCodeBatchPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        if (userId != null) {
            pageReqVO.setUserId(userId.toString());
        }
        PageResult<ActivationCodeBatchRespVO> pageResult = codeBatchService.getCodeBatchPageList(pageReqVO);
        return success(pageResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出激活码批次 Excel")
    @PreAuthorize("@ss.hasPermission('activation:code-batch:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCodeBatchExcel(@Valid ActivationCodeBatchPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ActivationCodeBatchDO> list = codeBatchService.getCodeBatchPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "激活码批次.xls", "数据", ActivationCodeBatchRespVO.class,
                        BeanUtils.toBean(list, ActivationCodeBatchRespVO.class));
    }

}