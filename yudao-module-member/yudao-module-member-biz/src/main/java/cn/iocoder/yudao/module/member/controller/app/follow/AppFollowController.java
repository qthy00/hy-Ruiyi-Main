package cn.iocoder.yudao.module.member.controller.app.follow;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.annotations.PreAuthenticated;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowRespVO;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import cn.iocoder.yudao.module.member.service.follow.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-16 15:44
 **/

@Tag(name = "用户 APP - 用户关注表")
@RestController
@RequestMapping("/member/follow")
@Validated
public class AppFollowController {

    @Resource
    private FollowService followService;

    @PostMapping("/create")
    @Operation(summary = "新增关注")
    @PreAuthenticated
    public CommonResult<Long> updateFollow(@RequestBody FollowSaveReqVO reqVO) {
        reqVO.setUerId(getLoginUserId());
        return success(followService.createFollow(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得当前用户的关注详情")
    public CommonResult<Map<String, List<?>>> getFollowInfo() {
        Map<String, List<?>> result = followService.getFollowByUerId(getLoginUserId());
        return success(result);
    }

}
