package cn.iocoder.yudao.module.cms.dal.mysql.config;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDataDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;

/**
 * 组合数据详情 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSettingsGroupDataMapper extends BaseMapperX<CmsSettingsGroupDataDO> {

    default PageResult<CmsSettingsGroupDataDO> selectPage(CmsSettingsGroupDataPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSettingsGroupDataDO>()
                .eqIfPresent(CmsSettingsGroupDataDO::getGid, reqVO.getGid())
                .eqIfPresent(CmsSettingsGroupDataDO::getValue, reqVO.getValue())
                .betweenIfPresent(CmsSettingsGroupDataDO::getAddTime, reqVO.getAddTime())
                .eqIfPresent(CmsSettingsGroupDataDO::getSort, reqVO.getSort())
                .eqIfPresent(CmsSettingsGroupDataDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsSettingsGroupDataDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSettingsGroupDataDO::getId));
    }

}