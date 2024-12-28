package cn.iocoder.yudao.module.member.controller.app.like;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.service.like.LikeService;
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
 * @date 2024-12-19 0:51
 **/
@Tag(name = "用户 APP - 用户点赞表")
@RestController
@RequestMapping("/member/like")
@Validated
public class AppLikeController {

    @Resource
    private LikeService likeService;

    @GetMapping("/status")
    @Operation(summary = "查询用户是否已点赞")
    @Parameter(name = "dataId", description = "信息编号", required = true)
    @Parameter(name = "type", description = "类型", required = true)
    public CommonResult<Boolean> getLikeStatus(@RequestParam("dataId") Long dataId,
                                               @RequestParam("type") Long type) {
        return success(likeService.getLikeStatus(dataId, type, getLoginUserId()));
    }

    //@PostMapping("/add")
    //@Operation(summary = "创建用户点赞记录")
    //@PreAuthenticated
    //public CommonResult<Long> createLike(@Valid @RequestBody LikeSaveReqVO reqVO) {
    //    reqVO.setUserId(getLoginUserId());
    //    return success(likeService.createLike(reqVO));
    //}


    //@PutMapping("/update")
    //@Operation(summary = "更新点赞记录")
    //@PreAuthorize("@ss.hasPermission('member:like:update')")
    //public CommonResult<Boolean> updateLike(@Valid @RequestBody LikeSaveReqVO reqVO) {
    //    likeService.updateLike(reqVO);
    //    return success(true);
    //}


}
