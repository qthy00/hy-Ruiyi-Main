package cn.iocoder.yudao.module.bbs.dal.dataobject.post;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 论坛帖子 DO
 *
 * @author Lilia
 */
@TableName("bbs_post")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForumPostDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户唯一码
     */
    private String uid;
    /**
     * 投票id
     */
    private Long voteId;
    /**
     * 话题ID
     */
    private String topicId;
    /**
     * 是否允许评论: 0 公开，1关注的人评论，2禁止评论
     */
    private Integer allow;
    /**
     * 是否精华
     */
    private Boolean essence;
    /**
     * 是否私密：0 公开， 1 私密
     */
    private Boolean privacy;
    /**
     * 是否推荐: 0 不推荐，1 推荐
     */
    private Boolean recommend;
    /**
     * 是否置顶
     */
    private Boolean top;
    /**
     * 帖子类型：0 图文 ，1文章，2视频 ，3投票
     */
    private Integer type;

    /**
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 是否为员工
     */
    private Boolean staff;
    /**
     * 媒体文件
     */
    private String media;
    /**
     * 状态 10.待审核 20.已发布 110.待审核删除 120.已发布删除
     */
    private Integer status;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 发红包Id
     */
    private String redEnvelopeId;
    /**
     * 权重
     */
    private Double weight;
    /**
     * 地区
     */
    private String area;

    /**
     * 最后回复时间
     */
    private LocalDateTime lastReplyTime;
    /**
     * 评论总数
     */
    private Long commentCount;
    /**
     * 查看总数
     */
    private Long viewCount;
    /**
     * 收藏量
     */
    private Integer collectCount;
    /**
     * 点赞量
     */
    private Integer likeCount;
    /**
     * 不赞同量
     */
    private Integer dislikeCount;

}