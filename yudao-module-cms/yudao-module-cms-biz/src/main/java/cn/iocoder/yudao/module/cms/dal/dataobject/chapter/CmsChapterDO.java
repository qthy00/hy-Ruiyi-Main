package cn.iocoder.yudao.module.cms.dal.dataobject.chapter;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 章节 DO
 *
 * @author Lilia
 */
@TableName("cms_column_chapter")
@KeySequence("cms_column_chapter_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsChapterDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 章节名
     */
    private String name;
    /**
     * 所属科目ID
     */
    private Long subjectId;
    /**
     * 所属站点ID
     */
    private Long siteId;

    private Integer myOrder;

}