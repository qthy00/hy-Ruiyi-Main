package cn.iocoder.yudao.module.tools.dal.dataobject.games.props;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 道具物品（方块大陆） DO
 *
 * @author Lilia
 */
@TableName("cms_tools_games_fkdl_prop")
@KeySequence("cms_tools_games_fkdl_prop_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsGamesPropsDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Integer id;
    /**
     * 道具类型，1武器，2防具，3材料，4其他
     */
    private Integer type;
    /**
     * 道具背景色，1=#dcdedf，2=#66e176，3=#35b8e4，4=#b143e1，5=#dfbb3b，6=
     */
    private Integer color;
    /**
     * T级，T1，T2等
     */
    private Integer level;
    /**
     * 道具名称
     */
    private String name;
    /**
     * 图片链接
     */
    private String fileUrl;
    /**
     * 是否禁用，0可用，非0禁用
     */
    private Integer status;
    /**
     * 排序号
     */
    private Integer sort;

}