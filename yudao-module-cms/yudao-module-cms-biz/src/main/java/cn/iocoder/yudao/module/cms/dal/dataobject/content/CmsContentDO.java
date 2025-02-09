package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import lombok.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 软件类资讯表 - 正常信息 DO
 *
 * @author 叶福东
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsContentDO extends BaseDO {
    // ========== 通用字段 ==========

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 所属站点id
     */
    private Long siteId;
    /**
     * 所属栏目id
     */
    private Long categoryId;


    /**
     * 是否原创
     *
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
     * 发布者ip
     */
    private String userIp;
    /**
     * 是否外链
     */
    private String chainUrl;
    /**
     * 是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别
     */
    private Boolean recommend;
    /**
     * 是否有评论(非默认值则读取评论相关表)
     */
    private Boolean comment;
    /**
     * 状态
     */
    private Integer status;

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

    private String creator;
    private String updater;

    // ========== 题库专属字段 ==========
    /**
     * 所属科目id
     */
    private Long subjectId;
    /**
     * 所属章节id
     */
    private Long chapterId;

    /**
     * 所属小节id
     */
    private Long sectionId;
    /**
     * 类型[0单项,1多选,2判断,4填空,5案例]
     */
    private Integer pattern;
    /**
     * 题目类型[0采集题,1历年真题,2AI出题,3用户上传]
     */
    private Integer questionType;
    /**
     * 试题难度[1-10星]
     */
    private Integer difficulty;
    /**
     * 题面内容
     */
    private String content;
    /**
     * 题目选项
     */
    private String optionBox;
    /**
     * 答案
     */
    private String answer;

    /**
     * 解析
     */
    private String analysis;

    /**
     * 考点
     */
    private String point;

    /**
     * 是否已去重
     */
    private Boolean duplicated;

    /**
     * 题目出处
     */
    private String origin;

    /**
     * 答题次数
     */
    private Long num;

    /**
     * 答题次数
     */
    private Long correctNum;

    /**
     * 是否关联科目
     */
    private Integer subjected;
    /**
     * 父级题目ID
     */
    private Long parentId;
    /**
     * 父级题目下的子题目排序
     */
    private Integer parentSonOrder;
    /**
     * 父级题目下的子题目类型
     */
    private Integer parentSonPattern;
    /**
     * 父级题目
     */
    private String parentQuestion;

    /**
     * 题目年份
     */
    private Integer questionYear;
    /**
     * 题目指纹
     */
    private Long fingerprint;


    /**
     * 租户Id
     */
    private Long tenantId;











}