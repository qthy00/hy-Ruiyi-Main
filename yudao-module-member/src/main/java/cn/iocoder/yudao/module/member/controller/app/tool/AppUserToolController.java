package cn.iocoder.yudao.module.member.controller.app.tool;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 用户工具访问记录")
@RestController
@RequestMapping("/member/tools/access")
@Validated
public class AppUserToolController {

    @Resource
    private MemberToolAccessService toolAccessService;

    @GetMapping("/{toolId}")
    @Operation(summary = "获取用户指定工具的权限")
    public CommonResult<MemberToolAccessRespVO> getToolAccess(@PathVariable("toolId") @NotNull @Min(0) Long toolId) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();

        MemberToolAccessRespVO toolAccess = toolAccessService.getToolAccess(toolId, userId, siteId);

        return success(toolAccess);
    }

    @GetMapping("/update/{toolId}")
    @Operation(summary = "更新用户指定工具的权限")
    public CommonResult<MemberToolAccessRespVO> updateToolAccess(@PathVariable("toolId") @NotNull @Min(0) Long toolId) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();

        MemberToolAccessRespVO toolAccess = toolAccessService.updateToolAccessDecrement(toolId, userId, siteId);

        return success(toolAccess);
    }


    @GetMapping("/clear-cache")
    @Operation(summary = "清除缓存")
    public CommonResult<Boolean> clearCache( Long toolId, Long userId) {
        toolAccessService.clearCache(toolId, userId);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取用户有权限的所有工具信息")
    public CommonResult<List<MemberToolAccessRespVO>> getUserTools() {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();

        List<MemberToolAccessRespVO> toolAccessList = toolAccessService.getUserTools(userId, siteId);

        return success(toolAccessList);
    }
}
