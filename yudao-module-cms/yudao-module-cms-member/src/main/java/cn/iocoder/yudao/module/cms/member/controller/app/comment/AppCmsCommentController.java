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
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.app.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentStatusType;
import cn.iocoder.yudao.module.cms.member.controller.app.comment.vo.AppCmsCommentOpReqVO;
import cn.iocoder.yudao.module.cms.member.controller.app.comment.vo.AppCommentReplyRespVO;
import cn.iocoder.yudao.module.cms.member.controller.app.comment.vo.AppCommentRespVO;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentReplyService;
import cn.iocoder.yudao.module.cms.service.comment.CmsCommentService;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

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

    private final MemberUserMapper memberUserMapper;

    private final CmsCommentReplyService cmsCommentReplyService;


    @GetMapping("/page")
    @Operation(summary = "获得评论列表")
    public CommonResult<PageResult<AppCommentRespVO>> getCommentPage(@Valid CmsCommentPageReqVO reqVO) {
        // 1. 初始化参数
        reqVO.setSiteId(ServletUtils.getCurrentSite());
        if (CollUtil.isEmpty(reqVO.getStatus())) {
            reqVO.setStatus(List.of(CommentStatusType.AUTO_PASSED, CommentStatusType.PASSED));
        }
        // 2. 查询分页评论数据
        PageResult<CmsCommentDO> pageResult = cmsCommentService.getCommentPage(reqVO);
        List<CmsCommentDO> commentList = pageResult.getList();
        if (CollUtil.isEmpty(commentList)) {
            return success(PageResult.empty());
        }
        // 3. 批量获取相关 ID
        List<Long> commentIds = commentList.stream().map(CmsCommentDO::getId).toList();
        Set<Long> userIds = commentList.stream().map(CmsCommentDO::getUid).filter(Objects::nonNull).collect(Collectors.toSet());
        // 4. 查询回复数据
        List<CmsCommentReplyDO> replyList = cmsCommentReplyService.getCommentReplyListByCommentIds(commentIds);
        Set<Long> replyUserIds = replyList.stream().map(CmsCommentReplyDO::getUid).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> toUserIds = replyList.stream().map(CmsCommentReplyDO::getToUid).filter(Objects::nonNull).collect(Collectors.toSet());

        userIds.addAll(replyUserIds);
        userIds.addAll(toUserIds);
        // 5. 查询用户信息
        Map<Long, MemberUserDO> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : memberUserMapper.selectByIds(userIds)
                .stream()
                .collect(Collectors.toMap(MemberUserDO::getId, user -> user));
        // 6. 构建回复 VO 并分组
        Map<String, String> ipAreaCache = new HashMap<>();
        List<AppCommentReplyRespVO> replies = BeanUtils.toBean(replyList, AppCommentReplyRespVO.class);
        replies.forEach(reply -> {
            MemberUserDO fromUser = userMap.get(reply.getUid());
            MemberUserDO toUser = userMap.get(reply.getUid());
            if (fromUser != null) {
                reply.setNickname(fromUser.getNickname());
                reply.setAvatar(fromUser.getAvatar());
            }
            if (toUser != null) {
                reply.setToNickname(toUser.getNickname());
            }
            String ip = reply.getIp();
            if (StrUtil.isNotBlank(ip)) {
                String area = ipAreaCache.computeIfAbsent(ip, ipStr ->
                        Optional.ofNullable(IPUtils.getArea(ipStr))
                                .map(Area::getName)
                                .orElse("未知"));
                reply.setArea(area);
            }
        });

        Map<Long, List<AppCommentReplyRespVO>> replyMap = replies.stream()
                .collect(Collectors.groupingBy(AppCommentReplyRespVO::getCommentId));

        // 7. 构建主评论 VO 列表
        List<AppCommentRespVO> voList = commentList.stream().map(comment  -> {
                    AppCommentRespVO vo = BeanUtils.toBean(comment , AppCommentRespVO.class);
                    // 设置用户昵称和头像
                    MemberUserDO member = userMap.get(vo.getUid());
                    if (member != null) {
                        vo.setNickname(member.getNickname());
                        vo.setAvatar(member.getAvatar());
                    }
                    String ip = vo.getIp();
                    if (StrUtil.isNotBlank(ip)) {
                        String area = ipAreaCache.computeIfAbsent(ip, ipStr ->
                                Optional.ofNullable(IPUtils.getArea(ipStr))
                                .map(Area::getName)
                                .orElse("未知"));
                        vo.setArea(area);
                    }
                    // 设置回复列表
                    vo.setReplyList(replyMap.get(vo.getId()));
                    return vo;
                })
                .toList();

        return success(new PageResult<>(voList, pageResult.getTotal()));
    }

    @PostMapping("/like")
    @Operation(summary = "点赞评论")
    @PermitAll
    public CommonResult<Boolean> likeComment(@Valid @RequestBody AppCmsCommentOpReqVO reqVO) {
        if("reply".equals(reqVO.getType())){
            cmsCommentReplyService.likeComment(reqVO.getId(), reqVO.getStatus());
        }else{
            cmsCommentService.likeComment(reqVO.getId(), reqVO.getStatus());
        }
        return success(true);
    }

    @PostMapping("/dislike")
    @Operation(summary = "点踩评论")
    @PermitAll
    public CommonResult<Boolean> dislikeComment(@Valid @RequestBody AppCmsCommentOpReqVO reqVO) {
        if("reply".equals(reqVO.getType())){
            cmsCommentReplyService.dislikeComment(reqVO.getId(), reqVO.getStatus());
        }else{
            cmsCommentService.dislikeComment(reqVO.getId(), reqVO.getStatus());
        }
        return success(true);
    }




    @GetMapping("/{type}/{dataId}")
    @Operation(summary = "评论列表，按时间（ID）倒序")
    @Parameters({
            @Parameter(name = "type", description = "类型", required = true, example = "1"),
            @Parameter(name = "dataId", description = "数据ID", required = true, example = "1"),
            @Parameter(name = "limit", description = "每页条数", required = false, example = "10"),
            @Parameter(name = "offset", description = "偏移量", required = false, example = "0")
    })
    @PermitAll
    public CommonResult<List<CommentVO>> getCommentList(@PathVariable("type") String type,
                                                        @PathVariable("dataId") Long dataId,
                                                        @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
                                                        @RequestParam(value = "offset", defaultValue = "0") Long offset) {
        List<CommentVO> list = this.cmsCommentService.getCommentList(type, dataId, limit, offset);
        return success(list);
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


    @PostMapping("/submit")
    @Operation(summary = "提交评论")
    @PermitAll
    public CommonResult<Long> submitComment(@RequestBody CommentSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        //reqVO.setUid(userId);
        Long comment = cmsCommentService.createComment(reqVO);
        return success(comment);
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
