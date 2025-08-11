package cn.iocoder.yudao.module.member.dal.dataobject.agreement;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户签署协议记录 DO
 *
 * @author Lilia
 */
@TableName("member_agreement_record")
@KeySequence("member_agreement_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgreementRecordDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 协议内容id
     */
    private Long agreementId;
    /**
     * 协议标题
     */
    private String agreementTitle;
    /**
     * 协议版本
     */
    private String version;
    /**
     * 是否已签署
     */
    private Boolean signed;
    /**
     * 签署时间
     */
    private LocalDateTime signedTime;
    /**
     * IP
     */
    private String ip;

}