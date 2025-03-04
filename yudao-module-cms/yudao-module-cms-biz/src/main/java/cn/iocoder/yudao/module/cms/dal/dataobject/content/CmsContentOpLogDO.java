package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 内容操作记录 DO
 *
 * @author Lilia
 */
@TableName("cms_content_op_log")
@KeySequence("cms_content_op_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsContentOpLogDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 内容ID
     */
    private Long contentId;
    /**
     * 操作方式
     */
    private String type;
    /**
     * 操作明细
     */
    private String details;
    /**
     * 操作人类型
     */
    private String operatorType;
    /**
     * 日志时间
     */
    private LocalDateTime logTime;

}