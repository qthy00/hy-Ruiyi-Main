package cn.iocoder.yudao.module.member.controller.admin.like;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeRespVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import cn.iocoder.yudao.module.member.service.like.MemberLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-19 0:51
 **/
@Tag(name = "管理后台 - 用户点赞表")
@RestController
@RequestMapping("/member/like")
@Validated
public class MemberLikeController {

    @Resource
    private MemberLikeService memberLikeService;

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户点赞表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:like:delete')")
    public CommonResult<Boolean> deleteLike(@RequestParam("id") Long id) {
        memberLikeService.deleteLike(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户点赞表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:like:query')")
    public CommonResult<LikeRespVO> getLike(@RequestParam("id") Long id) {
        MemberLikeDO like = memberLikeService.getLike(id);
        return success(BeanUtils.toBean(like, LikeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户点赞表分页")
    @PreAuthorize("@ss.hasPermission('member:like:query')")
    public CommonResult<PageResult<LikeRespVO>> getLikePage(@Valid LikePageReqVO pageReqVO) {
        PageResult<MemberLikeDO> pageResult = memberLikeService.getLikePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, LikeRespVO.class));
    }


}