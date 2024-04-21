package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.module.cms.convert.db.DBConvert;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.module.infra.convert.codegen.CodegenConvert;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 数据表导入的 Builder，负责：
 *  1. 将数据库的表 {@link TableInfo} 定义，构建成 {@link CmsDataTableDO}
 *  2. 将数据库的列 {@link TableField} 构定义，建成 {@link CmsDataColumnDO}
 * @date 2024/4/20 11:30
 **/
@Component
public class CmsDataBuilder {

    public static CmsDataTableDO buildTable(TableInfo tableInfo) {
        return DBConvert.INSTANCE.convert(tableInfo);
    }

    public static List<CmsDataColumnDO> buildColumns(Long tableId, List<TableField> tableFields) {
        List<CmsDataColumnDO> columns = DBConvert.INSTANCE.convertList(tableFields);
        for (CmsDataColumnDO column : columns) {
            column.setTableId(tableId);
        }
        return columns;
    }


}
