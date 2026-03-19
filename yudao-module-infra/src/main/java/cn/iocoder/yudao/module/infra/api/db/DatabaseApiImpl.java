package cn.iocoder.yudao.module.infra.api.db;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.api.db.dto.DBTableColumnVO;
import cn.iocoder.yudao.module.infra.api.db.dto.DatabaseTableVO;
import cn.iocoder.yudao.module.infra.convert.codegen.CodegenConvert;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.db.DataSourceConfigDO;
import cn.iocoder.yudao.module.infra.service.db.DatabaseTableService;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * @author Lilia
 * @Description 数据库表查询
 * @date 2025/2/23 00:52
 **/
@Service
@Validated
public class DatabaseApiImpl implements DatabaseApi{

    @Resource
    private DatabaseTableService databaseTableService;


    @Override
    public List<DatabaseTableVO> getTableList0(Long dataSourceConfigId) {
        List<TableInfo> list = databaseTableService.getTableList0(dataSourceConfigId, null);
        return BeanUtils.toBean(list, DatabaseTableVO.class);
    }

    @Override
    public Long getMasterDataSourceConfigId() {
        return DataSourceConfigDO.ID_MASTER;
    }

    @Override
    public DatabaseTableVO getTableByName(Long dataSourceConfigId, String tableName) {
        TableInfo table = databaseTableService.getTable(dataSourceConfigId, tableName);
        List<CodegenColumnDO> columns = CodegenConvert.INSTANCE.convertList(table.getFields());
        DatabaseTableVO respVO = BeanUtils.toBean(table, DatabaseTableVO.class);
        List<DBTableColumnVO> fields = BeanUtils.toBean(columns, DBTableColumnVO.class);
        respVO.setFields(fields);
        return respVO;
    }

}
