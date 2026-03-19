package cn.iocoder.yudao.module.member.dal.dataobject.like;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeDataTypeEnum;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeVoteTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 用户点赞表 DO
 *
 * @author Lilia
 */
@TableName("member_like")
@KeySequence("member_like_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberLikeDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 会员ID
     */
    private Long userId;
    /**
     * 点赞信息类型: 0 论坛帖子
     * {@link MemberLikeDataTypeEnum}
     */
    private String dataType;
    /**
     * 点赞信息ID
     */
    private Long dataId;

    /**
     * 操作类型 0 撤销 1 点赞 2 点踩
     * {@link MemberLikeVoteTypeEnum}
     */
    private Integer voteType;



}