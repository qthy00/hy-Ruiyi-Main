package cn.iocoder.yudao.framework.datasource.domain;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseNoDelDO;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 16:38
 **/
@Data
public abstract class BackupBaseEntity<T> extends BaseNoDelDO implements IBackupEntity<T> {

    /**
     * 备份ID
     */
    @TableId(value = "backup_id", type = IdType.INPUT)
    private Long backupId;

    /**
     * 备份时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime backupTime;

    /**
     * 备份操作人
     */
    @TableField(fill = FieldFill.INSERT, jdbcType = JdbcType.VARCHAR)
    private String backupBy;

    /**
     * 备注
     */
    private String backupRemark;

    @Override
    public void setBackupRemark(String remark){
        this.backupRemark = remark;
    }

    @Override
    public void setBackupId(Long backupId){
        this.backupId = backupId;
    }

}
