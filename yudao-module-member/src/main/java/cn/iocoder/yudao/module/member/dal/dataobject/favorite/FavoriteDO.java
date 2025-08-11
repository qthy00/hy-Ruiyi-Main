package cn.iocoder.yudao.module.member.dal.dataobject.favorite;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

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
    private String type;
    /**
     * 收藏信息ID
     */
    private Long dataId;


    private Long siteId;

}