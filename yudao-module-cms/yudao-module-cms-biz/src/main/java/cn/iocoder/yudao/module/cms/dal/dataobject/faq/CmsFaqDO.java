package cn.iocoder.yudao.module.cms.dal.dataobject.faq;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 常见问题 DO
 *
 * @author Lilia
 */
@TableName("cms_faq")
@KeySequence("cms_faq_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsFaqDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 问题标题
     */
    private String question;
    /**
     * 问题解答内容
     */
    private String answer;
    /**
     * 问题分类
     */
    private Integer category;
    /**
     * 排序
     */
    private Integer sort;

}