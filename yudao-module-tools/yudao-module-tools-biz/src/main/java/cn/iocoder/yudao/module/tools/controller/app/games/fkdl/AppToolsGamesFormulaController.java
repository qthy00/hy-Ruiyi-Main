package cn.iocoder.yudao.module.tools.controller.app.games.fkdl;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.fkdl.vo.ToolsGamesFormulaSaveReqVO;
import cn.iocoder.yudao.module.tools.service.games.fkdl.ToolsGamesFormulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户App - 方块大陆-合成公式")
@RestController
@RequestMapping("/tools/games-formula")
@Validated
public class AppToolsGamesFormulaController {

    @Resource
    private ToolsGamesFormulaService gamesFormulaService;

    @PostMapping("/create")
    @Operation(summary = "创建方块大陆-合成公式")
    @PermitAll
    public CommonResult<Integer> createGamesFormula(@Valid @RequestBody ToolsGamesFormulaSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        if(userId == null){
            return CommonResult.error(401, "用户未登录");
        }
        createReqVO.setAuthor(userId.toString());
        return success(gamesFormulaService.createGamesFormula(createReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得方块大陆-合成公式")
    @Parameter(name = "game", description = "游戏名", required = true)
    @Parameters(value = {
            @Parameter(name = "id", description = "编号", required = true, example = "1024"),
            @Parameter(name = "game", description = "游戏名", required = true)
    })
    @PermitAll
    public CommonResult<ToolsGamesFormulaRespVO> getGamesFormula(@RequestParam("id") Integer id,
                                                                 @RequestParam("game") String game) {
        return success(gamesFormulaService.getGamesFormula(id, game));
    }

    @GetMapping("/query")
    @Operation(summary = "获得方块大陆-合成公式的组合结果")
    @Parameters(value = {
            @Parameter(name = "propA", description = "物品A", required = true),
            @Parameter(name = "propB", description = "物品B", required = true),
            @Parameter(name = "game", description = "游戏名", required = true)
    })
    @PermitAll
    public CommonResult<List<ToolsGamesFormulaRespVO>> getGamesFormulaResult(@RequestParam("propA") Integer idA,
                                                                            @RequestParam("propB") Integer idB,
                                                                             @RequestParam("game") String game) {

        Long userId = getLoginUserId();
        List<ToolsGamesFormulaRespVO> formulas = gamesFormulaService.getByUnorderedFields(idA, idB, userId ,game);
        return success(formulas);
    }


    @GetMapping("/list")
    @Operation(summary = "查询合成方法")
    @Parameters(value = {
            @Parameter(name = "resultId", description = "结果物品", required = true),
            @Parameter(name = "game", description = "游戏名", required = true)
    })
    @PermitAll
    public CommonResult<List<ToolsGamesFormulaRespVO>> getGamesFormulaList(@RequestParam("resultId") Integer resultId,
                                                                           @RequestParam("game") String game) {
        Long userId = getLoginUserId();
        List<ToolsGamesFormulaRespVO> formulas = gamesFormulaService.getGamesFormulaListByResultId(resultId, userId, game);
        return success(formulas);
    }

}