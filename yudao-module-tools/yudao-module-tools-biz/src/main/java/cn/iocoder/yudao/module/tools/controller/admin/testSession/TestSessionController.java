package cn.iocoder.yudao.module.tools.controller.admin.testSession;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.TestSessionPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.TestSessionRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.TestSessionSaveReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.TestSessionDO;
import cn.iocoder.yudao.module.tools.service.testSession.TestSessionService;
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

@Tag(name = "管理后台 - 测试记录")
@RestController
@RequestMapping("/tools/test-session")
@Validated
public class TestSessionController {

    @Resource
    private TestSessionService testSessionService;

    @PostMapping("/create")
    @Operation(summary = "创建测试记录")
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:create')")
    public CommonResult<Long> createTestSession(@Valid @RequestBody TestSessionSaveReqVO createReqVO) {
        return success(testSessionService.createTestSession(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新测试记录")
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:update')")
    public CommonResult<Boolean> updateTestSession(@Valid @RequestBody TestSessionSaveReqVO updateReqVO) {
        testSessionService.updateTestSession(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除测试记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:delete')")
    public CommonResult<Boolean> deleteTestSession(@RequestParam("id") Long id) {
        testSessionService.deleteTestSession(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得测试记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:query')")
    public CommonResult<TestSessionRespVO> getTestSession(@RequestParam("id") Long id) {
        TestSessionDO testSession = testSessionService.getTestSession(id);
        return success(BeanUtils.toBean(testSession, TestSessionRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得测试记录分页")
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:query')")
    public CommonResult<PageResult<TestSessionRespVO>> getTestSessionPage(@Valid TestSessionPageReqVO pageReqVO) {
        PageResult<TestSessionDO> pageResult = testSessionService.getTestSessionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TestSessionRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出测试记录 Excel")
    @PreAuthorize("@ss.hasPermission('cms:tools-test-session:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTestSessionExcel(@Valid TestSessionPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TestSessionDO> list = testSessionService.getTestSessionPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "测试记录.xls", "数据", TestSessionRespVO.class,
                        BeanUtils.toBean(list, TestSessionRespVO.class));
    }

}