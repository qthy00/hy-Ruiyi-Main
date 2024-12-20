package cn.iocoder.yudao.module.bbs.controller.app.post;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.annotations.PreAuthenticated;
import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.ForumPostSaveReqVO;
import cn.iocoder.yudao.module.bbs.controller.admin.topic.vo.TopicRespVO;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageVO;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostRespVO;
import cn.iocoder.yudao.module.bbs.controller.app.topic.vo.AppTopicRespVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.module.bbs.convert.post.ForumPostConvert;
import cn.iocoder.yudao.module.bbs.dal.dataobject.topic.TopicDO;
import cn.iocoder.yudao.module.bbs.service.post.ForumPostService;
import cn.iocoder.yudao.module.bbs.service.topic.TopicService;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.checkerframework.checker.units.qual.K;
import org.jetbrains.annotations.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.awt.*;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-09 1:40
 **/
@Tag(name = "用户 APP - 论坛帖子")
@RestController
@RequestMapping("/bbs/post")
@Validated
public class AppForumPostController {
    @Resource
    private ForumPostService forumPostService;

    @Resource
    private TopicService topicService;

    @Resource
    private MemberUserApi memberUserApi;

    @PostMapping("/publish")
    @Operation(summary = "发布帖子")
    @PreAuthenticated
    public CommonResult<Long> createForumPost(@RequestBody ForumPostSaveReqVO createReqVO) {
        return success(forumPostService.createForumPost(createReqVO, getClientIP()));
    }

    @PostMapping("/permission")
    @Operation(summary = "设置权限")
    @PreAuthenticated
    public CommonResult<Boolean> updatePostPermission(@RequestBody ForumPostSaveReqVO updateReqVO) {
        forumPostService.updatePostPermission(updateReqVO);
        return success(true);
    }

    @GetMapping("/lastPost")
    @Operation(summary = "获得帖子分页")
    public CommonResult<PageResult<AppForumPostPageVO>> getForumPost(@Valid AppForumPostPageReqVO pageReqVO) {
        PageResult<ForumPostDO> pageResult = forumPostService.getLastPostPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 拼接数据
        List<MemberUserRespDTO> userList = memberUserApi.getUserListByUid(
                convertList(pageResult.getList(), ForumPostDO::getUid));
        List<TopicDO> topicList = null;
        if(pageReqVO.getTopicId() == null){
            topicList = topicService.getListByIds(
                    convertList(pageResult.getList(), ForumPostDO::getTopicId));
        }

        return success(ForumPostConvert.INSTANCE.convertPage(pageResult, userList, topicList));
    }

    @GetMapping("/get")
    @Operation(summary = "获得帖子详情")
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    public CommonResult<AppForumPostRespVO> getPost(@RequestParam("id") Long id) {
        ForumPostDO topicDO = forumPostService.getForumPost(id);
        if (topicDO == null) {
            return success(null);
        }
        MemberUserRespDTO user = memberUserApi.getUserByUid(topicDO.getUid());
        List<TopicDO> topicList = null;
        if(StrUtil.isNotEmpty(topicDO.getTopicId())){
            topicList = topicService.getListByIds(Collections.singleton(topicDO.getTopicId()));
        }

        return success(ForumPostConvert.INSTANCE.convert(topicDO, user, topicList));
    }

    @DeleteMapping(value = "/delete")
    @Operation(summary = "删除帖子")
    @PreAuthenticated
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    public CommonResult<Boolean> deleteFavorite(@RequestParam("id") Long id){
        forumPostService.deleteForumPost(id);
        return success(true);
    }

    @GetMapping("/like")
    @Operation(summary = "赞同")
    @PreAuthenticated
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    @Parameter(name = "status", description = "状态", required = true, example = "1")
    public CommonResult<Long> updatePostLike(@RequestParam("id") Long id, @RequestParam("status") Integer status) {
        return success(forumPostService.updatePostLike(id, status));
    }

    @GetMapping("/collect")
    @Operation(summary = "收藏")
    @PreAuthenticated
    @Parameter(name = "id", description = "帖子ID", required = true, example = "1")
    @Parameter(name = "status", description = "状态", required = true, example = "1")
    public CommonResult<Long> updatePostCollect(@RequestParam("id") Long id, @RequestParam("status") Integer status) {
        return success(forumPostService.updatePostCollect(id, status));
    }

}
