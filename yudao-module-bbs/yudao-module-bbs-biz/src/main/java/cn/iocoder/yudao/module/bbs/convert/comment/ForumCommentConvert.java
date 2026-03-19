package cn.iocoder.yudao.module.bbs.convert.comment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumReplyPageVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ForumReplyDO;
import cn.iocoder.yudao.module.member.api.like.dto.MemberLikeDTO;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-22 8:37
 **/
@Mapper
public interface ForumCommentConvert {

    ForumCommentConvert INSTANCE = Mappers.getMapper(ForumCommentConvert.class);

    default PageResult<AppForumCommentPageVO> convertPage(PageResult<ForumCommentDO> page,
                                                          List<MemberUserRespDTO> userList,
                                                          List<ForumReplyDO> replyList,
                                                          List<MemberLikeDTO> likeStatus){

        // 如果用户列表为空，直接返回空的页面结果
        if (userList == null || userList.isEmpty()) {
            return new PageResult<>();
        }
        // 转换为 Map，以便快速查找
        Map<Long,ForumCommentDO> commentMap = CollectionUtils.convertMap(page.getList(), ForumCommentDO::getId);
        Map<String, MemberUserRespDTO> userMap = CollectionUtils.convertMap(userList, MemberUserRespDTO::getUid);
        Map<Long, MemberLikeDTO> likeMap = CollectionUtils.convertMap(likeStatus, MemberLikeDTO::getDataId);
        Map<Long, List<ForumReplyDO>> replyMap = replyList.stream().collect(Collectors.groupingBy(ForumReplyDO::getCommentId));


        PageResult<AppForumCommentPageVO> voPageResult = BeanUtils.toBean(page,AppForumCommentPageVO.class);

        voPageResult.getList().forEach(vo -> {
            MemberUserRespDTO user = userMap.get(vo.getUid());
            ForumCommentDO comment = commentMap.get(vo.getId());
            MemberLikeDTO like = likeMap.get(vo.getId());
            if (user != null && comment != null) {
                // 设置字段
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());

                Area area = IPUtils.getArea(comment.getIp());
                if (!"全球".equals(area.getName())) {
                    vo.setArea(area.getName());
                }
                List<ForumReplyDO> replies = replyMap.get(vo.getId());
                if(replies != null){
                    vo.setReplies(convertReply(replies, userMap, likeMap));
                }

                if(like != null){
                    vo.setIsLiked(like.getType() == 1);
                    vo.setIsDisliked(like.getType() == 2);
                }
            }
        });
        return voPageResult;
    }

    default List<AppForumReplyPageVO> convertReply(List<ForumReplyDO> replies,
                                                   Map<String, MemberUserRespDTO> userMap,
                                                   Map<Long, MemberLikeDTO> likeMap) {
        Map<Long, ForumReplyDO> replyMap = CollectionUtils.convertMap(replies, ForumReplyDO::getId);

        List<AppForumReplyPageVO> voResult = BeanUtils.toBean(replies, AppForumReplyPageVO.class);

        voResult.forEach(vo -> {
            ForumReplyDO reply = replyMap.get(vo.getId());
            MemberUserRespDTO user = userMap.get(vo.getUid());
            MemberUserRespDTO toUser = userMap.get(reply.getToUid());
            MemberLikeDTO like = likeMap.get(vo.getId());

            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
            if(toUser != null){
                vo.setToUserName(toUser.getNickname());
            }
            Area area = IPUtils.getArea(reply.getIp());
            if (!"全球".equals(area.getName())) {
                vo.setArea(area.getName());
            }

            if(like != null){
                vo.setIsLiked(like.getType() == 3);
                vo.setIsDisliked(like.getType() == 4);
            }
        });

        return voResult;
    }


    default PageResult<AppForumReplyPageVO> convertReplyPage(PageResult<ForumReplyDO> page,
                                                             List<MemberUserRespDTO> userList,
                                                             List<MemberLikeDTO> likeStatus){
        // 转换为 Map，以便快速查找
        Map<Long, MemberLikeDTO> likeMap = CollectionUtils.convertMap(likeStatus, MemberLikeDTO::getDataId);
        Map<String, MemberUserRespDTO> userMap = CollectionUtils.convertMap(userList, MemberUserRespDTO::getUid);

        PageResult<AppForumReplyPageVO> voPageResult = BeanUtils.toBean(page, AppForumReplyPageVO.class);

        voPageResult.setList(convertReply(page.getList(), userMap, likeMap));
        return voPageResult;
    }
}
