package cn.iocoder.yudao.framework.datasource.domain;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description 备份表Entity接口
 * @date 2025/2/24 15:50
 **/
public interface IBackupEntity<T> {

    T toSourceEntity();

    void setBackupRemark(String backupRemark);

    //Long getBackupId();
    //
    //void setBackupId(Long backupId);
    //
    //String getBackupBy();
    //
    //void setBackupBy(String backupBy);
    //
    //LocalDateTime getBackupTime();
    //
    //void setBackupTime(LocalDateTime backupTime);
    //
    //String getBackupRemark();
    //
    //void setBackupRemark(String backupRemark);
}
