package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;
import lombok.Data;

import java.time.ZoneOffset;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 09:47
 **/
@Data
public class CommentVO {

    private Long commentId;

    private Long parentId;

    private String dataId;

    private String sourceTitle;

    private String sourceUrl;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论时间
     */
    private Long commentTime;

    /**
     * 逻辑删除标识
     */
    private Boolean deleted;

    /**
     * IP
     */
    private String ip;

    /**
     * 属地
     */
    private String location;

    /**
     * 客户端类型
     */
    private String clientType;

    /**
     * 回复数
     */
    private int replyCount;

    /**
     * 如果是回复类型，且回复的也是回复类型评论，则需要设置回复的用户ID
     */
    private MemberCacheVO replyUser;

    /**
     * 评论提交人信息
     */
    private MemberCacheVO user;

    /**
     * 回复列表
     */
    private List<CommentVO> replyList;

    public static CommentVO newInstance(CmsCommentDO comment) {
        CommentVO vo = new CommentVO();
        vo.setCommentId(comment.getId());
        //vo.setParentId(comment.getParentId());
        //vo.setDataId(comment.getSourceId());
        //vo.setClientType(comment.getClientType());
        vo.setCommentTime(comment.getCreateTime().toInstant(ZoneOffset.UTC).toEpochMilli());
        vo.setDeleted(comment.getDeleted());
        vo.setIp(comment.getIp());
        //vo.setLikeCount(comment.getLikeCount());
        //vo.setLocation(comment.getLocation());
        //vo.setReplyCount(comment.getReplyCount());
        if (!DataSourceEnum.isDeleted(comment.getDeleted())) {
            vo.setContent(comment.getContent());
        }
        return vo;
    }
}
