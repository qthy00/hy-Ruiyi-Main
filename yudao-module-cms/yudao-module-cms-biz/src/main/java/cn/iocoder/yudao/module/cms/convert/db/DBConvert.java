package cn.iocoder.yudao.module.cms.convert.db;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataColumnRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataDetailRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTableRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.CodegenDetailRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.column.CodegenColumnRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.codegen.vo.table.CodegenTableRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenTableDO;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import org.apache.ibatis.type.JdbcType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Lilia
 * @Description 将数据库表信息转换为相应的DO对象
 * @date 2024/4/20 10:53
 **/
@Mapper
public interface DBConvert {
    DBConvert INSTANCE = Mappers.getMapper(DBConvert.class);

    // ========== TableInfo 相关 ==========

    @Mappings({
            @Mapping(source = "name", target = "tableName", qualifiedByName = "removePrefix"),
            @Mapping(source = "comment", target = "description"),
    })
    CmsDataTableDO convert(TableInfo bean);

    List<CmsDataColumnDO> convertList(List<TableField> list);

    @Mappings({
            @Mapping(source = "name", target = "columnName"),
            @Mapping(source = "metaInfo.jdbcType", target = "dataType", qualifiedByName = "getDataType"),
            @Mapping(source = "comment", target = "columnComment"),
            @Mapping(source = "metaInfo.nullable", target = "nullable"),
            @Mapping(source = "keyFlag", target = "primaryKey"),
            @Mapping(source = "keyIdentityFlag", target = "autoIncrement"),
            @Mapping(source = "metaInfo.length", target = "length"),
            @Mapping(source = "metaInfo.scale", target = "scale"),
            @Mapping(source = "metaInfo.defaultValue", target = "defaultValue"),
    })
    CmsDataColumnDO convert(TableField bean);

    @Named("getDataType")
    default String getDataType(JdbcType jdbcType) {
        return jdbcType.name();
    }

    // ========== 其它 ==========

    default CmsDataDetailRespVO convert(CmsDataTableDO table, List<CmsDataColumnDO> columns) {
        CmsDataDetailRespVO respVO = new CmsDataDetailRespVO();
        respVO.setTable(BeanUtils.toBean(table, CmsDataTableRespVO.class));
        respVO.setColumns(BeanUtils.toBean(columns, CmsDataColumnRespVO.class));
        return respVO;
    }
    @Named("removePrefix")
    default String removePrefix(String name) {
        return name.startsWith("cms_info_") ? name.substring("cms_info_".length()) : name;
    }
}
