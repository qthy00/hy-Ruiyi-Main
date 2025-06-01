package cn.iocoder.yudao.module.cms.member.controller.app.comment;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CmsCommentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentSubmitReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentStatusType;
import cn.iocoder.yudao.module.cms.member.controller.app.comment.vo.*;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentReplyService;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeDataTypeEnum;
import cn.iocoder.yudao.module.member.service.like.MemberLikeService;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.checkerframework.checker.units.qual.N;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 10:53
 **/
@Tag(name = "用户 APP - 评论")
@RestController
@RequestMapping("/member/comment")
@Validated
@RequiredArgsConstructor
public class AppCmsCommentController {

    private final CmsCommentService cmsCommentService;

    private final MemberLikeService memberLikeService;

    private final MemberStatDataService memberStatDataService;

    private final CmsCommentReplyService cmsCommentReplyService;


    @GetMapping("/page")
    @Operation(summary = "获得评论列表")
    public CommonResult<PageResult<AppCommentRespVO>> getCommentPage(@Valid CmsCommentPageReqVO reqVO) {
        Long userId = getLoginUserId();
        if( userId == null) {
            return error( 404, "用户未登录");
        }
        // 1. 初始化参数
        reqVO.setSiteId(ServletUtils.getCurrentSite());
        if (CollUtil.isEmpty(reqVO.getStatus())) {
            reqVO.setStatus(List.of(CommentStatusType.AUTO_PASSED, CommentStatusType.PASSED));
        }
        // 2. 获取评论数据
        PageResult<CmsCommentDO> pageResult = cmsCommentService.getCommentPage(reqVO);
        List<CmsCommentDO> commentList = pageResult.getList();
        if (CollUtil.isEmpty(commentList)) {
            return success(PageResult.empty());
        }
        List<Long> commentIds = commentList.stream().map(CmsCommentDO::getId).toList();
        Map<Long, Integer> commentLikeMap = memberLikeService.getUserLikeStatusMap(userId, MemberLikeDataTypeEnum.CMS_COMMENT.getCode(), commentIds);



        // 3. 获取回复及其点赞状态
        List<CmsCommentReplyDO> replyList = cmsCommentReplyService.getCommentReplyListByCommentIds(commentIds);
        Map<Long, List<AppCommentReplyRespVO>> replyMap = buildReplyMap(replyList, userId);

        // 4. 构建主评论 VO 列表
        Map<String, String> ipAreaCache = new HashMap<>();
        List<AppCommentRespVO> voList = commentList.stream().map(comment  -> {
                    AppCommentRespVO vo = BeanUtils.toBean(comment , AppCommentRespVO.class);
                    // 设置用户昵称和头像
                    loadMemberInfo(vo, vo.getUid());
                    vo.setArea(resolveIpArea(vo.getIp(), ipAreaCache));
                    vo.setReplyList(replyMap.get(vo.getId()));
                    setLikeStatus(vo, commentLikeMap.get(vo.getId()));
                    return vo;
                })
                .toList();

        return success(new PageResult<>(voList, pageResult.getTotal()));
    }

    private Map<Long, List<AppCommentReplyRespVO>> buildReplyMap(List<CmsCommentReplyDO> replyList, Long userId) {
        // Step 1: 按 commentId 分组，并保留每组最多 3 条（按 ID 倒序）
        Map<Long, List<CmsCommentReplyDO>> topRepliesGrouped = replyList.stream()
                .collect(Collectors.groupingBy(CmsCommentReplyDO::getCommentId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(CmsCommentReplyDO::getLikeCount).reversed())
                                        .limit(3)
                                        .toList()
                        )
                ));

        // Step 2: 展平成待处理列表
        List<CmsCommentReplyDO> topReplies = topRepliesGrouped.values().stream()
                .flatMap(List::stream)
                .toList();
        // Step 3: 获取点赞映射
        List<Long> replyIds = topReplies.stream().map(CmsCommentReplyDO::getId).toList();
        Map<Long, Integer> replyLikeMap = memberLikeService.getUserLikeStatusMap(userId, MemberLikeDataTypeEnum.CMS_COMMENT_REPLY.getCode(), replyIds);
        Map<String, String> ipAreaCache = new HashMap<>();
        // Step 4: 构建 VO + 设置状态
        List<AppCommentReplyRespVO> replies = BeanUtils.toBean(topReplies, AppCommentReplyRespVO.class);
        for (AppCommentReplyRespVO reply : replies) {
            loadMemberInfo(reply, reply.getUid());
            reply.setToNickname(Optional.ofNullable(memberStatDataService.getMemberCache(reply.getToUid()))
                    .map(MemberCacheVO::getDisplayName).orElse("匿名"));
            reply.setArea(resolveIpArea(reply.getIp(), ipAreaCache));
            setLikeStatus(reply, replyLikeMap.get(reply.getId()));
        }
        // Step 5: 再按 commentId 分组返回
        return replies.stream().collect(Collectors.groupingBy(AppCommentReplyRespVO::getCommentId));
    }

    private void setLikeStatus(AbstractCommentLikeVO vo, Integer status) {
        vo.setLikedByCurrentUser(status != null && status == 1);
        vo.setDislikedByCurrentUser(status != null && status == 2);
    }

    private void loadMemberInfo(AbstractCommentUserVO vo, Long uid) {
        MemberCacheVO user = memberStatDataService.getMemberCache(uid);
        if (user != null) {
            vo.setNickname(user.getDisplayName());
            vo.setAvatar(user.getAvatar());
        }
    }

    private String resolveIpArea(String ip, Map<String, String> cache) {
        if (StrUtil.isBlank(ip)) return null;
        return cache.computeIfAbsent(ip, ipStr ->
                Optional.ofNullable(IPUtils.getArea(ipStr))
                        .map(Area::getName)
                        .orElse("未知"));
    }



    @PostMapping("/submit")
    @Operation(summary = "提交评论")
    @PermitAll
    public CommonResult<Boolean> submitComment(@RequestBody CommentSubmitReqVO reqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setUid(userId);
        reqVO.setSiteId(siteId);
        cmsCommentService.submitComment(reqVO);
        return success(true);
    }




    @GetMapping("/reply/{commentId}")
    @Operation(summary = "获取评论回复列表，按时间（ID）倒序")
    @Parameters({
            @Parameter(name = "commentId", description = "评论ID", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getCommentReplyList(@PathVariable @Min(1) Long commentId,
                                                        @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
                                                        @RequestParam(value = "offset", defaultValue = "0") Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentReplyList(commentId, limit, offset);
        return success(list);
    }




    @DeleteMapping("/{commentId}")
    @Operation(summary = "删除评论")
    @PermitAll
    public CommonResult<Boolean> deleteMyComment(@PathVariable @Min(1) Long commentId) {
        Long userId = getLoginUserId();
        cmsCommentService.deleteUserComment(commentId, userId);
        return success(true);
    }






    @GetMapping("/user/{uid}")
    @Operation(summary = "获取用户评论列表")
    @Parameters({
            @Parameter(name = "uid", description = "用户ID", required = true, example = "1"),
            @Parameter(name = "type", description = "类型", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getMemberCommentList(@PathVariable Long uid,
                                                              @RequestParam String type,
                                                              @RequestParam(required = false, defaultValue = "10") @Min(1) Integer limit,
                                                              @RequestParam(required = false, defaultValue = "0") @Min(0) Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentListByMember(type, uid, limit, offset, false);
        return success(list);
    }
}
