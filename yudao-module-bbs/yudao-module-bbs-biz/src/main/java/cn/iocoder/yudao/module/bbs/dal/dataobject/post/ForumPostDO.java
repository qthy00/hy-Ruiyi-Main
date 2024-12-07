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
     * 用户名
     */
    private String userName;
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
    private Long topicId;
    /**
     * 是否允许评论
     */
    private Boolean allow;
    /**
     * 是否精华
     */
    private Boolean essence;
    /**
     * 是否置顶
     */
    private Boolean top;
    /**
     * 帖子类型：0 图文 ，1文章，2视频 ，3投票
     */
    private Integer type;
    /**
     * 评论总数
     */
    private Long commentCount;
    /**
     * 查看总数
     */
    private Long viewCount;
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
     * 是否使用Markdown
     */
    private Boolean markdown;
    /**
     * Markdown内容
     */
    private String markdownContent;
    /**
     * 权重
     */
    private Double weight;
    /**
     * 地址
     */
    private String address;
    /**
     * 经度
     */
    private Double longitude;
    /**
     * 纬度
     */
    private Double latitude;
    /**
     * 最后回复时间
     */
    private LocalDateTime lastReplyTime;
    /**
     * 收藏量
     */
    private Integer favoriteCount;
    /**
     * 点赞量
     */
    private Integer liked;
    /**
     * 不赞同量
     */
    private Integer dislike;

}