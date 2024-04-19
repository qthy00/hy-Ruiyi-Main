package cn.iocoder.yudao.module.cms.dal.mysql.config;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import org.apache.ibatis.annotations.Mapper;


/**
 * 数据表字段定义 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsDataColumnMapper extends BaseMapperX<CmsDataColumnDO> {

    default List<CmsDataColumnDO> selectListByTableId(Long tableId) {
        return selectList(new LambdaQueryWrapperX<CmsDataColumnDO>()
                .eq(CmsDataColumnDO::getTableId, tableId)
                .orderByAsc(CmsDataColumnDO::getId));
    }

    default void deleteListByTableId(Long tableId) {
        delete(new LambdaQueryWrapperX<CmsDataColumnDO>()
                .eq(CmsDataColumnDO::getTableId, tableId));
    }

}