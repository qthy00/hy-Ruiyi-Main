package cn.iocoder.yudao.module.tools.controller.app.games.props;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.tools.controller.admin.games.props.vo.ToolsGamesPropsPageReqVO;
import cn.iocoder.yudao.module.tools.controller.admin.games.props.vo.ToolsGamesPropsRespVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.games.props.ToolsGamesPropsDO;
import cn.iocoder.yudao.module.tools.service.games.props.ToolsGamesPropsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/1 05:00
 **/
@Tag(name = "用户App - 道具物品（方块大陆）")
@RestController
@RequestMapping("/tools/games-props")
@Validated
public class AppToolsGamesPropsController {

    @Resource
    private ToolsGamesPropsService gamesPropsService;

    @GetMapping("/page")
    @Operation(summary = "获得道具物品（方块大陆）分页")
    @PermitAll
    public CommonResult<List<ToolsGamesPropsRespVO>> getGamesPropsPage(@Valid ToolsGamesPropsPageReqVO pageReqVO) {
        List<ToolsGamesPropsDO> list = gamesPropsService.getGamesPropsList(pageReqVO);
        return success(BeanUtils.toBean(list, ToolsGamesPropsRespVO.class));
    }
}
