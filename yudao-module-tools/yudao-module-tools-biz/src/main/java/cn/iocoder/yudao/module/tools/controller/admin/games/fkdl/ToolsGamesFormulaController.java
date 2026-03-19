package cn.iocoder.yudao.module.tools.controller.admin.games.fkdl;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.service.games.fkdl.ToolsGamesFormulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 方块大陆-合成公式")
@RestController
@RequestMapping("/tools/games-formula")
@Validated
public class ToolsGamesFormulaController {

    @Resource
    private ToolsGamesFormulaService gamesFormulaService;


    @GetMapping("/uncheck")
    @Operation(summary = "查询未审核的配方")
    @PreAuthorize("@ss.hasPermission('cms:tools-fkdl:query')")
    public CommonResult<PageResult<ToolsGamesFormulaRespVO>> getUncheckPage(@Valid ToolsGamesFormulaPageReqVO pageReqVO) {
        return success(gamesFormulaService.getUncheckPage(pageReqVO));
    }

    @GetMapping("/check")
    @Operation(summary = "审核通过")
    @PreAuthorize("@ss.hasPermission('cms:tools-fkdl:audit')")
    @Parameters(value = {
            @Parameter(name = "id", description = "编号", required = true),
            @Parameter(name = "game", description = "游戏名", required = true)
    })
    public CommonResult<Boolean> passed(@RequestParam("id") Integer id, @RequestParam("game") String game) {
        gamesFormulaService.passed(id, game);
        return success(true);
    }


    @DeleteMapping("/denied")
    @Operation(summary = "删除方块大陆-合成公式")
    @Parameters(value = {
            @Parameter(name = "id", description = "编号", required = true),
            @Parameter(name = "game", description = "游戏名", required = true)
    })
    @PreAuthorize("@ss.hasPermission('cms:tools-fkdl:delete')")
    public CommonResult<Boolean> deleteGamesFormula(@RequestParam("id") Integer id, @RequestParam("game") String game) {
        gamesFormulaService.deleteGamesFormula(id, game);
        return success(true);
    }

}