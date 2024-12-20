package cn.iocoder.yudao.module.member.dal.dataobject.favorite;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户收藏表 DO
 *
 * @author Lilia
 */
@TableName("member_favorites")
@KeySequence("member_favorites_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 会员ID
     */
    private Long userId;
    /**
     * 收藏类型: 0 论坛帖子
     */
    private Integer type;
    /**
     * 收藏信息ID
     */
    private Long dataId;

}