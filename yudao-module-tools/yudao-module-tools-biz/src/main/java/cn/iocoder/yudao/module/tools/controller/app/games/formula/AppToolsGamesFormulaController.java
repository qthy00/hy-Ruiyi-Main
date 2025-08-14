package cn.iocoder.yudao.module.tools.controller.app.games.formula;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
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
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户App - 方块大陆-合成公式")
@RestController
@RequestMapping("/tools/games-formula")
@Validated
public class AppToolsGamesFormulaController {

    @Resource
    private ToolsGamesFormulaService gamesFormulaService;

    @Resource
    private MemberUserService memberUserService;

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

        Long userId = getLoginUserId();
        List<ToolsGamesFormulaDO> formulas = gamesFormulaService.getByUnorderedFields(idA, idB, userId);
        Set<Long> userIds = formulas.stream()
                .map(ToolsGamesFormulaDO::getAuthor)
                .filter(StrUtils::isNotEmpty)
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        List<MemberUserDO> userList = memberUserService.getUserList(userIds);
        Map<Long, MemberUserDO> userMap = userList.stream().collect(Collectors.toMap(MemberUserDO::getId, user->user));

        // 转换为 VO 并绑定作者昵称
        List<ToolsGamesFormulaRespVO> voList = BeanUtils.toBean(formulas, ToolsGamesFormulaRespVO.class);
        voList.forEach(item -> {
            Long authorId = null;
            try {
                authorId = Long.valueOf(item.getAuthor());
            } catch (NumberFormatException e) {
                // 解析失败保持null
            }
            MemberUserDO member = authorId != null ? userMap.get(authorId) : null;
            String authorName = (member != null) ?
                    Objects.toString(member.getNickname(), member.getUid()) : "未知作者";
            item.setAuthor(authorName);
        });


        return success(voList);
    }


    @GetMapping("/list")
    @Operation(summary = "查询合成方法")
    @Parameter(name = "resultId", description = "结果物品", required = true)
    @PermitAll
    public CommonResult<List<ToolsGamesFormulaRespVO>> getGamesFormulaList(@RequestParam("resultId") Integer resultId) {
        Long userId = getLoginUserId();
        List<ToolsGamesFormulaDO> formulas = gamesFormulaService.getGamesFormulaListByResultId(resultId, userId);

        Set<Long> userIds = formulas.stream()
                .map(ToolsGamesFormulaDO::getAuthor)
                .filter(StrUtils::isNotEmpty)
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        List<MemberUserDO> userList = memberUserService.getUserList(userIds);
        Map<Long, MemberUserDO> userMap = userList.stream().collect(Collectors.toMap(MemberUserDO::getId, user->user));

        // 转换为 VO 并绑定作者昵称
        List<ToolsGamesFormulaRespVO> voList = BeanUtils.toBean(formulas, ToolsGamesFormulaRespVO.class);
        voList.forEach(item -> {
            Long authorId = null;
            try {
                authorId = Long.valueOf(item.getAuthor());
            } catch (NumberFormatException e) {
                // 解析失败保持null
            }
            MemberUserDO member = authorId != null ? userMap.get(authorId) : null;
            String authorName = (member != null) ?
                    Objects.toString(member.getNickname(), member.getUid()) : "未知作者";
            item.setAuthor(authorName);
        });

        return success(voList);
    }

}