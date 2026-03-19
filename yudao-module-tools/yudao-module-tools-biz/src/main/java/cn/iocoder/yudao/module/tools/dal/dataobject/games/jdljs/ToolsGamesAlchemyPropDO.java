package cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 简单的炼金术-道具物品 DO
 *
 * @author Lilia
 */
@TableName("cms_tools_games_jddljs_prop")
@KeySequence("cms_tools_games_jddljs_prop_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsGamesAlchemyPropDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Integer id;
    /**
     * 道具类型1-12，1水，2火，3土，4气
     */
    private Integer type;
    /**
     * 道具背景色，1白=#dcdedf，2绿=#66e176，3蓝=#35b8e4，4紫=#b143e1，5黄=#dfbb3b，6橙=#ec8635，7红=#eb4a4a，8=
     */
    private Integer color;
    /**
     * 没有
     */
    private Integer level;
    /**
     * 道具名称
     */
    private String name;
    /**
     * 英文名称
     */
    private String eName;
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