package cn.iocoder.yudao.module.cms.dal.dataobject.section;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 章节下的小节 DO
 *
 * @author Lilia
 */
@TableName("cms_column_section")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSectionDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 小节名
     */
    private String name;
    /**
     * 所属章节ID
     */
    private Long chapterId;
    /**
     * 所属站点ID
     */
    private Long siteId;

    private Integer myOrder;

}