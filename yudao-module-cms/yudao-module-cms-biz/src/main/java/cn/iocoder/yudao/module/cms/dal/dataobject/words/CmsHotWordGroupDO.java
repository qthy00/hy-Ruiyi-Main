package cn.iocoder.yudao.module.cms.dal.dataobject.words;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 热词分组 DO
 *
 * @author Lilia
 */
@TableName(CmsHotWordGroupDO.TABLE_NAME)
@KeySequence("cms_hot_word_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsHotWordGroupDO extends BaseDO {

    public static final String TABLE_NAME = "cms_hot_word_group";

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 名称
     */
    private String name;
    /**
     * 编码
     */
    private String code;
    /**
     * 排序
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;
    /**
     * 所属站点
     */
    private String owner;
    /**
     * 总词数
     */
    private Long wordTotal;

}