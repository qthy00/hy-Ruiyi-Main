package cn.iocoder.yudao.module.member.controller.app.favorite;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.service.favorite.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-20 0:25
 **/
@Tag(name = "用户 APP - 用户收藏表")
@RestController
@RequestMapping("/member/collect")
@Validated
public class AppMemberFavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @GetMapping("/status")
    @Operation(summary = "查询用户是否已收藏")
    @Parameter(name = "dataId", description = "信息编号", required = true)
    @Parameter(name = "type", description = "类型", required = true)
    public CommonResult<Boolean> getCollectStatus(@RequestParam("dataId") Long dataId,
                                                  @RequestParam("type") String type) {
        return success(favoriteService.getCollectStatus(dataId, type, getLoginUserId()));
    }

}
