package cn.iocoder.yudao.module.cms.dal.dataobject.infonewssoftpublish;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 软件类资讯表 - 正常信息 DO
 *
 * @author 叶福东
 */
@TableName("cms_info_news_soft_publish")
@KeySequence("cms_info_news_soft_publish_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoNewsSoftPublishDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 站点id
     */
    private Long siteId;
    /**
     * 归属栏目id
     */
    private Long classId;
    /**
     * 是否原创-cms_info_original字典
     *
     * 枚举 {@link TODO cms_info_original 对应的类}
     */
    private Integer infoOriginal;
    /**
     * 标题
     */
    private String title;
    /**
     * 副标题
     */
    private String titleSub;
    /**
     * 精简一句话
     */
    private String titleEssence;
    /**
     * 关键字
     */
    private String keyword;
    /**
     * 标题图片
     */
    private String titleImage;
    /**
     * 宣传展示图
     */
    private String promoImage;
    /**
     * 内容简介
     */
    private String contentIntro;
    /**
     * 内容正文
     */
    private String contentText;
    /**
     * 关联id
     */
    private String linkId;
    /**
     * 信息来源
     */
    private String infoSource;
    /**
     * 发布者id
     */
    private Long userId;
    /**
     * 发布者ip
     */
    private String userIp;
    /**
     * 是否外链
     */
    private String chainUrl;
    /**
     * 是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean paid;
    /**
     * 是否有评论(非默认值则读取评论相关表)
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean comment;
    /**
     * 状态
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Boolean status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;
    /**
     * 点击次数
     */
    private Long countClick;
    /**
     * 赞次数
     */
    private Long countLike;
    /**
     * 踩次数
     */
    private Long countDisliking;
    /**
     * 收藏次数
     */
    private Long countCollection;
    /**
     * 评分
     */
    private BigDecimal countScore;

}