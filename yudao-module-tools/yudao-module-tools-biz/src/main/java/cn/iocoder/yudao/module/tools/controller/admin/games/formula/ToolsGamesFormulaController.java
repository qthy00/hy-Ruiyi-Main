package cn.iocoder.yudao.module.tools.controller.admin.games.formula;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaRespVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.formula.vo.ToolsGamesFormulaSaveReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.props.ToolsGamesPropsDO;
import cn.iocoder.yudao.module.tools.service.games.props.ToolsGamesPropsService;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Resource
    private ToolsGamesPropsService gamesPropsService;

    @Resource
    private MemberUserApi memberUserApi;

    @GetMapping("/uncheck")
    @Operation(summary = "查询未审核的配方")
    public CommonResult<PageResult<ToolsGamesFormulaRespVO>> getUncheckPage(@Valid ToolsGamesFormulaPageReqVO pageReqVO) {
        pageReqVO.setIsExamine(1);
        PageResult<ToolsGamesFormulaDO> pageResult = gamesFormulaService.getGamesFormulaPage(pageReqVO);

        List<ToolsGamesFormulaDO> list = pageResult.getList();
        if(list.isEmpty()){
            return success(BeanUtils.toBean(pageResult, ToolsGamesFormulaRespVO.class));
        }

        Set<Long> userIds = list.stream()
                .map(ToolsGamesFormulaDO::getAuthor)
                .filter(StrUtils::isNotEmpty)
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);

        Set<Integer> propIds = list.stream()
                .flatMap(item -> Stream.of(item.getPropaId(), item.getPropbId(), item.getResultId()))
                .collect(Collectors.toSet());

        List<ToolsGamesPropsDO> gamesPropsList = gamesPropsService.getGamesPropsList(propIds);

        Map<Integer, ToolsGamesPropsDO> propMap = gamesPropsList.stream()
                .collect(Collectors.toMap(ToolsGamesPropsDO::getId, item -> item));


        // 转换为 VO 并绑定作者昵称
        List<ToolsGamesFormulaRespVO> voList = BeanUtils.toBean(list, ToolsGamesFormulaRespVO.class);
        voList.forEach(item -> {
            Long authorId = null;
            try {
                authorId = Long.valueOf(item.getAuthor());
            } catch (NumberFormatException e) {
                // 解析失败保持null
            }
            MemberUserRespDTO member = authorId != null ? userMap.get(authorId) : null;
            String authorName = (member != null) ?
                    Objects.toString(member.getNickname(), member.getUid()) : "未知作者";
            item.setAuthor(authorName);



            ToolsGamesPropsDO prop1 = propMap.get(item.getPropaId());
            ToolsGamesPropsDO prop2 = propMap.get(item.getPropbId());
            ToolsGamesPropsDO prop3 = propMap.get(item.getResultId());

            item.setPropaName(prop1 != null ? prop1.getName() : "未知道具");
            item.setPropbName(prop1 != null ? prop2.getName() : "未知道具");
            item.setResultName(prop1 != null ? prop3.getName() : "未知道具");

            item.setPropaUrl(prop1 != null ? prop1.getFileUrl() : "");
            item.setPropbUrl(prop1 != null ? prop2.getFileUrl() : "");
            item.setResultUrl(prop1 != null ? prop3.getFileUrl() : "");

            item.setPropaColor(prop1 != null ? prop1.getColor() : 0);
            item.setPropbColor(prop1 != null ? prop2.getColor() : 0);
            item.setResultColor(prop1 != null ? prop3.getColor() : 0);

        });
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }


    @GetMapping("/check")
    @Operation(summary = "审核通过")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> passed(@RequestParam("id") Integer id) {
        gamesFormulaService.passed(id);
        return success(true);
    }



    @GetMapping("/page")
    @Operation(summary = "获得方块大陆-合成公式分页")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:query')")
    public CommonResult<PageResult<ToolsGamesFormulaRespVO>> getGamesFormulaPage(@Valid ToolsGamesFormulaPageReqVO pageReqVO) {
        PageResult<ToolsGamesFormulaDO> pageResult = gamesFormulaService.getGamesFormulaPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ToolsGamesFormulaRespVO.class));
    }


    @PostMapping("/create")
    @Operation(summary = "创建方块大陆-合成公式")
    @PreAuthorize("@ss.hasPermission('tools:games-formula:create')")
    public CommonResult<Integer> createGamesFormula(@Valid @RequestBody ToolsGamesFormulaSaveReqVO createReqVO) {

        return success(gamesFormulaService.createGamesFormula(createReqVO));
    }

    @DeleteMapping("/denied")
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

}