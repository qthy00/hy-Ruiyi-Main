package cn.iocoder.yudao.module.bbs.controller.app.comment;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.annotations.PreAuthenticated;
import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.ForumCommentSaveReqVO;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.ReplySaveReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentLikeReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumReplyPageVO;
import cn.iocoder.yudao.module.bbs.convert.comment.ForumCommentConvert;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
import cn.iocoder.yudao.module.bbs.service.comment.ForumCommentService;
import cn.iocoder.yudao.module.bbs.service.reply.ReplyService;
import cn.iocoder.yudao.module.member.api.like.MemberLikeApi;
import cn.iocoder.yudao.module.member.api.like.dto.MemberLikeDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-21 5:24
 **/
@Tag(name = "用户 APP - 论坛评论")
@RestController
@RequestMapping("/bbs/comment")
@Validated
public class AppForumCommentController {

    @Resource
    private ForumCommentService forumCommentService;

    @Resource
    private ReplyService replyService;

    @Resource
    private MemberUserApi memberUserApi;

    @Resource
    private MemberLikeApi memberLikeApi;

    @PostMapping("/add")
    @Operation(summary = "发布评论")
    @PreAuthenticated
    public CommonResult<Long> createComment(@RequestBody ForumCommentSaveReqVO reqVO){
        return success(forumCommentService.createForumComment(reqVO, getClientIP()));
    }

    @PostMapping("/reply")
    @Operation(summary = "回复帖子")
    @PreAuthenticated
    public CommonResult<Long> createReply(@RequestBody ReplySaveReqVO reqVO){
        return success(replyService.createReply(reqVO, getClientIP()));
    }

    @GetMapping("/page")
    @Operation(summary = "获得评论分页")
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    public CommonResult<PageResult<AppForumCommentPageVO>> getCommentList(@Valid AppForumCommentPageReqVO pageReqVO) {
        PageResult<ForumCommentDO> pageResult = forumCommentService.getCommentPageByPostId(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        //获取回复列表
        List<ReplyDO> replyList = replyService.getReplyByCommentIds(
                convertSet(pageResult.getList(), ForumCommentDO::getId)
        );
        // 拼接数据
        Set<String> uids = convertSet(pageResult.getList(), ForumCommentDO::getUid);
        uids.addAll(convertSet(replyList, ReplyDO::getUid));
        uids.addAll(convertSet(replyList, ReplyDO::getToUid));
        List<MemberUserRespDTO> userList = memberUserApi.getUserListByUid(uids);

        List<MemberLikeDTO> likeStatus = memberLikeApi.getLikeStatus(List.of(1, 2, 3, 4), getLoginUserId());

        return  success(ForumCommentConvert.INSTANCE.convertPage(pageResult, userList, replyList, likeStatus));
    }

    @GetMapping("/reply-page")
    @Operation(summary = "获取回复分页")
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    public CommonResult<PageResult<AppForumReplyPageVO>> getReplyList(@Valid AppForumCommentPageReqVO pageReqVO) {
        PageResult<ReplyDO> pageResult = replyService.getReplyPageByCommentId(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        // 拼接数据
        Set<String> uids = convertSet(pageResult.getList(), ReplyDO::getUid);
        uids.addAll(convertSet(pageResult.getList(), ReplyDO::getToUid));
        List<MemberUserRespDTO> userList = memberUserApi.getUserListByUid(uids);

        List<MemberLikeDTO> likeStatus = memberLikeApi.getLikeStatus(List.of(3, 4), getLoginUserId());

        return  success(ForumCommentConvert.INSTANCE.convertReplyPage(pageResult, userList, likeStatus));
    }


    @GetMapping("/like")
    @Operation(summary = "赞同评论")
    @PreAuthenticated
    public CommonResult<Long> updateCommentLike(@Valid AppForumCommentLikeReqVO reqVO) {
        return success(forumCommentService.updateCommentLike(reqVO));
    }

    @GetMapping("/like-reply")
    @Operation(summary = "赞同回复")
    @PreAuthenticated
    public CommonResult<Long> updateReplyLike(@Valid AppForumCommentLikeReqVO reqVO) {
        return success(replyService.updateReplyLike(reqVO));
    }
}
