package cn.iocoder.yudao.module.cms.dal.dataobject.words;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 标签词 DO
 *
 * @author Lilia
 */
@TableName(CmsTagWordDO.TABLE_NAME)
@KeySequence("cms_tag_word_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsTagWordDO extends BaseDO {

    public static final String TABLE_NAME = "cms_tag_word";

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 所有者ID（冗余字段，与TagWordGroup.ownerId同步）
     */
    private String owner;

    /**
     * 分组ID
     */
    private Long groupId;
    /**
     * 词汇
     */
    private String word;
    /**
     * 跳转链接
     */
    private String logo;
    /**
     * 引用次数
     */
    private Integer useCount;
    /**
     * 点击次数
     */
    private Long hitCount;
    /**
     * 排序标识
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;
    /**
     * 图片预览路径
     */
    @TableField(exist = false)
    private String src;

}