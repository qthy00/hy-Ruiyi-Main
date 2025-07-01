package cn.iocoder.yudao.module.tools.controller.admin.games.props;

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

import cn.iocoder.yudao.module.tools.controller.admin.games.props.vo.*;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.props.ToolsGamesPropsDO;
import cn.iocoder.yudao.module.tools.service.games.props.ToolsGamesPropsService;

@Tag(name = "管理后台 - 道具物品（方块大陆）")
@RestController
@RequestMapping("/tools/games-props")
@Validated
public class ToolsGamesPropsController {

    @Resource
    private ToolsGamesPropsService gamesPropsService;

    @PostMapping("/create")
    @Operation(summary = "创建道具物品（方块大陆）")
    @PreAuthorize("@ss.hasPermission('tools:games-props:create')")
    public CommonResult<Integer> createGamesProps(@Valid @RequestBody ToolsGamesPropsSaveReqVO createReqVO) {
        return success(gamesPropsService.createGamesProps(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新道具物品（方块大陆）")
    @PreAuthorize("@ss.hasPermission('tools:games-props:update')")
    public CommonResult<Boolean> updateGamesProps(@Valid @RequestBody ToolsGamesPropsSaveReqVO updateReqVO) {
        gamesPropsService.updateGamesProps(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除道具物品（方块大陆）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('tools:games-props:delete')")
    public CommonResult<Boolean> deleteGamesProps(@RequestParam("id") Integer id) {
        gamesPropsService.deleteGamesProps(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得道具物品（方块大陆）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('tools:games-props:query')")
    public CommonResult<ToolsGamesPropsRespVO> getGamesProps(@RequestParam("id") Integer id) {
        ToolsGamesPropsDO gamesProps = gamesPropsService.getGamesProps(id);
        return success(BeanUtils.toBean(gamesProps, ToolsGamesPropsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得道具物品（方块大陆）分页")
    @PreAuthorize("@ss.hasPermission('tools:games-props:query')")
    public CommonResult<PageResult<ToolsGamesPropsRespVO>> getGamesPropsPage(@Valid ToolsGamesPropsPageReqVO pageReqVO) {
        PageResult<ToolsGamesPropsDO> pageResult = gamesPropsService.getGamesPropsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ToolsGamesPropsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出道具物品（方块大陆） Excel")
    @PreAuthorize("@ss.hasPermission('tools:games-props:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportGamesPropsExcel(@Valid ToolsGamesPropsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ToolsGamesPropsDO> list = gamesPropsService.getGamesPropsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "道具物品（方块大陆）.xls", "数据", ToolsGamesPropsRespVO.class,
                        BeanUtils.toBean(list, ToolsGamesPropsRespVO.class));
    }

}