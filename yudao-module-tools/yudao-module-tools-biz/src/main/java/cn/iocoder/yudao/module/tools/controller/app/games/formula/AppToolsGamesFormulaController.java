package cn.iocoder.yudao.module.tools.controller.app.games.formula;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaSaveReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.formula.ToolsGamesFormulaDO;
import cn.iocoder.yudao.module.tools.service.games.formula.ToolsGamesFormulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
        //Long userId = getLoginUserId();
        createReqVO.setAuthor("100");
        return success(gamesFormulaService.createGamesFormula(createReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得方块大陆-合成公式")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PermitAll
    public CommonResult<ToolsGamesFormulaRespVO> getGamesFormula(@RequestParam("id") Integer id) {
        ToolsGamesFormulaDO gamesFormula = gamesFormulaService.getGamesFormula(id);
        return success(BeanUtils.toBean(gamesFormula, ToolsGamesFormulaRespVO.class));
    }

    @GetMapping("/query")
    @Operation(summary = "获得方块大陆-合成公式的组合结果")
    @Parameter(name = "propA", description = "物品A", required = true)
    @Parameter(name = "propB", description = "物品B", required = true)
    @PermitAll
    public CommonResult<List<ToolsGamesFormulaRespVO>> getGamesFormulaResult(@RequestParam("propA") Integer idA,
                                                                       @RequestParam("propB") Integer idB) {
        List<ToolsGamesFormulaDO> result = gamesFormulaService.getByUnorderedFields(idA, idB);
        return success(BeanUtils.toBean(result, ToolsGamesFormulaRespVO.class));
    }


    @GetMapping("/list")
    @Operation(summary = "查询合成方法")
    @Parameter(name = "resultId", description = "结果物品", required = true)
    @PermitAll
    public CommonResult<List<ToolsGamesFormulaRespVO>> getGamesFormulaList(@RequestParam("resultId") Integer resultId) {
        List<ToolsGamesFormulaDO> result = gamesFormulaService.getGamesFormulaListByResultId(resultId);
        return success(BeanUtils.toBean(result, ToolsGamesFormulaRespVO.class));
    }


}