package cn.iocoder.yudao.module.member.controller.app.like;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.redis.MemberLikeDAO;
import cn.iocoder.yudao.module.member.service.like.MemberLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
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
    private MemberLikeService memberLikeService;

    @Resource
    private MemberLikeDAO memberLikeDAO;

    @GetMapping("/status")
    @Operation(summary = "查询用户是否已点赞")
    @Parameter(name = "dataId", description = "信息编号", required = true)
    @Parameter(name = "type", description = "类型", required = true)
    public CommonResult<Boolean> getLikeStatus(@RequestParam("dataId") Long dataId,
                                               @RequestParam("type") Long type) {
        return success(memberLikeService.getLikeStatus(dataId, type, getLoginUserId()));
    }

    @PostMapping("/vote")
    @Operation(summary = "用户点赞记录")
    public CommonResult<Boolean> createLike(@Valid @RequestBody LikeSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        if (userId == null){
            return error(404, "用户未登录");
        }
        memberLikeDAO.vote(userId, reqVO.getDataType(), reqVO.getDataId(), reqVO.getVoteType());
        return success(true);
    }




}
