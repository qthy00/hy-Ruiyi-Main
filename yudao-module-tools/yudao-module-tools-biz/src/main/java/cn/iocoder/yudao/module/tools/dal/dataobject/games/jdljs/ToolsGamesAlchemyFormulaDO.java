package cn.iocoder.yudao.module.tools.dal.dataobject.games.jdljs;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 简单的炼金术-合成公式 DO
 *
 * @author Lilia
 */
@TableName("cms_tools_games_jddljs_formula")
@KeySequence("cms_tools_games_jddljs_formula_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsGamesAlchemyFormulaDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Integer id;
    /**
     * 道具1
     */
    private Integer propaId;
    /**
     * 道具2
     */
    private Integer propbId;
    /**
     * 合成结果
     */
    private Integer resultId;
    /**
     * 合成概率，1至100
     */
    private Integer percentage;
    /**
     * 配方提交者
     */
    private String author;
    /**
     * 是否已审核，默认0未审核，用户提交未审核，则只有用户自己可以查询到。
     */
    private Integer isExamine;


}