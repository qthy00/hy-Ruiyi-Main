package cn.iocoder.yudao.module.member.dal.dataobject.follow;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户关注表 DO
 *
 * @author Lilia
 */
@TableName("member_follow")
@KeySequence("member_follow_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 用户UID
     */
    private Long uerId;
    /**
     * 关注话题id
     */
    private Long topicId;
    /**
     * 关注用户id
     */
    private String memberId;
    /**
     * 类型：0 用户 1 话题
     */
    private Integer type;

}