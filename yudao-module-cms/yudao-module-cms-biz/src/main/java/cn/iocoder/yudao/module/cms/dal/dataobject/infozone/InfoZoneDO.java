package cn.iocoder.yudao.module.cms.dal.dataobject.infozone;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 专区管理 DO
 *
 * @author 叶福东
 */
@TableName("cms_info_zone")
@KeySequence("cms_info_zone_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoZoneDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 归属栏目id
     */
    private Long classId;
    /**
     * 关联信息id
     */
    private String linkId;
    /**
     * 专区名称
     */
    private String name;
    /**
     * 专区别名
     */
    private String bnama;
    /**
     * 标题
     */
    private String title;
    /**
     * 专区路由
     */
    private String classUrl;
    /**
     * 搜索关键字
     */
    private String keyword;
    /**
     * 专区图片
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
     * 所属系统模型ID
     */
    private Integer modelId;
    /**
     * 列表模板ID
     */
    private Integer listTempId;
    /**
     * 内容模板ID
     */
    private Integer contentTempId;
    /**
     * 点击数
     */
    private Long onclick;
    /**
     * 显示总记录数
     */
    private Integer maxNum;
    /**
     * 排序
     */
    private Integer myOrder;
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
    /**
     * 信息默认是否审核
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Integer isChecked;
    /**
     * 是否开启评论
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Integer isOpenComment;
    /**
     * 是否开放投稿
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Integer isOpenContribute;
    /**
     * 状态
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 站点id
     */
    private Long siteId;

}