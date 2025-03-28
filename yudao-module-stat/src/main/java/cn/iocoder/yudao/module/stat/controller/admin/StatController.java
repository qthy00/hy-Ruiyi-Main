package cn.iocoder.yudao.module.stat.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.TreeNode;
import cn.iocoder.yudao.module.stat.service.IStatService;
import cn.iocoder.yudao.module.stat.user.preference.StatIndexPreference;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:39
 **/
@Tag(name = "管理后台 - 统计")
@RestController
@RequestMapping("/stat")
@Validated
@RequiredArgsConstructor
public class StatController {

    private final IStatService statService;

    private final AdminUserApi adminUserApi;

    @GetMapping("/menu/tree")
    @Operation(summary = "获得统计菜单树")
    public CommonResult<Map<String, Object>> bindStatTreeData() {
        List<TreeNode<String>> treeMenus = this.statService.getStatMenuTree();
        Long userId = getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        Map<String, Object> treeData = Map.of("treeData", treeMenus, "defaultMenu", StatIndexPreference.getValue(user.getPreferences()));
        return success(treeData);
    }

    @GetMapping("/menu/options")
    @Operation(summary = "获得统计菜单选项")
    public CommonResult<List<TreeNode<String>>> bindStatTreeSelector() {
        return success(this.statService.getStatMenuTree());
    }

}
