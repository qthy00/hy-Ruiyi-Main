package cn.iocoder.yudao.framework.datasource.domain;

/**
 * @author Lilia
 * @Description entity支持备份接口
 * @date 2025/2/24 15:49
 **/
public interface IBackupable<B> {

    B toBackupEntity();
}
