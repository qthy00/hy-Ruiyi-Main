package cn.iocoder.yudao.module.cms.dal.mysql.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTablePageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据表管理 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsDataTableMapper extends BaseMapperX<CmsDataTableDO> {

    default PageResult<CmsDataTableDO> selectPage(CmsDataTablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsDataTableDO>()
                .eqIfPresent(CmsDataTableDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsDataTableDO::getTableName, reqVO.getTableName())
                .likeIfPresent(CmsDataTableDO::getName, reqVO.getName())
                .orderByDesc(CmsDataTableDO::getId));
    }

    default CmsDataTableDO selectByTableNameAndDataSourceConfigId(String tableName, Long dataSourceConfigId) {
        return selectOne(CmsDataTableDO::getTableName, tableName, CmsDataTableDO::getDataSourceConfigId, dataSourceConfigId);
    }
}