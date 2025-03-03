package cn.iocoder.yudao.module.cms.dal.dataobject.contentRela;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 相关内容 DO
 *
 * @author Lilia
 */
@TableName("cms_content_rela")
@KeySequence("cms_content_rela_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsContentRelaDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 内容ID
     */
    private Long contentId;
    /**
     * 关联内容ID
     */
    private Long relaContentId;
    /**
     * 备注
     */
    private String remark;
    /**
     * 所属站点ID
     */
    private Long siteId;

}