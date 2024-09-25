package cn.iocoder.yudao.module.cms.dal.mysql.config;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;

/**
 * 组合数据 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSettingsGroupMapper extends BaseMapperX<CmsSettingsGroupDO> {

    default PageResult<CmsSettingsGroupDO> selectPage(CmsSettingsGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSettingsGroupDO>()
                .eqIfPresent(CmsSettingsGroupDO::getCateId, reqVO.getCateId())
                .eqIfPresent(CmsSettingsGroupDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsSettingsGroupDO::getName, reqVO.getName())
                .eqIfPresent(CmsSettingsGroupDO::getInfo, reqVO.getInfo())
                .likeIfPresent(CmsSettingsGroupDO::getConfigName, reqVO.getConfigName())
                .eqIfPresent(CmsSettingsGroupDO::getFields, reqVO.getFields())
                .betweenIfPresent(CmsSettingsGroupDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSettingsGroupDO::getId));
    }

}