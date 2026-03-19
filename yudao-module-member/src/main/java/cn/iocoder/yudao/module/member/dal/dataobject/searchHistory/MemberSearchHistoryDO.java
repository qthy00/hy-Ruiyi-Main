package cn.iocoder.yudao.module.member.dal.dataobject.searchHistory;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 用户搜索记录表 DO
 *
 * @author Lilia
 */
@TableName("member_search")
@KeySequence("member_search_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSearchHistoryDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户uid
     */
    private Integer uid;
    /**
     * 搜索关键词
     */
    private String keyword;
    /**
     * 关键词分词
     */
    private String vicword;
    /**
     * 搜索次数
     */
    private Integer num;
    /**
     * 搜索结果
     */
    private String result;

}