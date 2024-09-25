package cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 信息内容数据表记录 DO
 *
 * @author 叶福东
 */
@TableName("cms_model_record")
@KeySequence("cms_model_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelRecordDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 表类型
     */
    private Integer type;
    /**
     * 表名称
     */
    private String bname;
    /**
     * 表说明
     */
    private String name;
    /**
     * 状态（0正常 1停用）
     */
    private Integer status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;

}