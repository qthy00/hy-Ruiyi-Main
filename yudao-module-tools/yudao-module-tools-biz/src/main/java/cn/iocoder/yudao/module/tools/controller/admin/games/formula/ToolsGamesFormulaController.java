package cn.iocoder.yudao.module.tools.controller.admin.games.formula;

import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaSaveReqVO;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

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

import cn.iocoder.yudao.module.tools.dal.dataobject.games.formula.ToolsGamesFormulaDO;
import cn.iocoder.yudao.module.tools.service.games.formula.ToolsGamesFormulaService;

@Tag(name = "管理后台 - 方块大陆-合成公式")
@RestController
@RequestMapping("/tools/games-formula")
@Validated
public class ToolsGamesFormulaController {

    @Resource
    private ToolsGamesFormulaService gamesFormulaService;

    @PostMapping("/create")
    @Operation(summary = "创建方块大陆-合成公式")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:create')")
    public CommonResult<Integer> createGamesFormula(@Valid @RequestBody ToolsGamesFormulaSaveReqVO createReqVO) {

        return success(gamesFormulaService.createGamesFormula(createReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除方块大陆-合成公式")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('tools:games-formula:delete')")
    public CommonResult<Boolean> deleteGamesFormula(@RequestParam("id") Integer id) {
        gamesFormulaService.deleteGamesFormula(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得方块大陆-合成公式")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:query')")
    public CommonResult<ToolsGamesFormulaRespVO> getGamesFormula(@RequestParam("id") Integer id) {
        ToolsGamesFormulaDO gamesFormula = gamesFormulaService.getGamesFormula(id);
        return success(BeanUtils.toBean(gamesFormula, ToolsGamesFormulaRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得方块大陆-合成公式分页")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:query')")
    public CommonResult<PageResult<ToolsGamesFormulaRespVO>> getGamesFormulaPage(@Valid ToolsGamesFormulaPageReqVO pageReqVO) {
        PageResult<ToolsGamesFormulaDO> pageResult = gamesFormulaService.getGamesFormulaPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ToolsGamesFormulaRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出方块大陆-合成公式 Excel")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportGamesFormulaExcel(@Valid ToolsGamesFormulaPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ToolsGamesFormulaDO> list = gamesFormulaService.getGamesFormulaPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "方块大陆-合成公式.xls", "数据", ToolsGamesFormulaRespVO.class,
                        BeanUtils.toBean(list, ToolsGamesFormulaRespVO.class));
    }

}