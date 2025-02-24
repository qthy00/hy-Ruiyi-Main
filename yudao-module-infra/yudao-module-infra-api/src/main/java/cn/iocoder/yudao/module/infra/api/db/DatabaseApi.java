package cn.iocoder.yudao.module.infra.api.db;

import cn.iocoder.yudao.module.infra.api.db.dto.DatabaseTableVO;
import com.baomidou.mybatisplus.core.metadata.TableInfo;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/23 00:51
 **/
public interface DatabaseApi {

    List<DatabaseTableVO> getTableList0(Long dataSourceConfigId);

    Long getMasterDataSourceConfigId();

    /**
     * 获得指定表名
     *
     * @param dataSourceConfigId 数据源配置的编号
     * @param tableName 表名称
     * @return 表
     */
    DatabaseTableVO getTableByName(Long dataSourceConfigId, String tableName);
}
