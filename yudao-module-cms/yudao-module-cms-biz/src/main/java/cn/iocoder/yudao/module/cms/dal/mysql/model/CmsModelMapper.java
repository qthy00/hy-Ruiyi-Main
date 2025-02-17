package cn.iocoder.yudao.module.cms.dal.mysql.model;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;

/**
 * 内容模型 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsModelMapper extends BaseMapperX<CmsModelDO> {

    default PageResult<CmsModelDO> selectPage(CmsModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsModelDO>()
                .eqIfPresent(CmsModelDO::getOwnerType, reqVO.getOwnerType())
                .eqIfPresent(CmsModelDO::getOwnerId, reqVO.getOwnerId())
                .likeIfPresent(CmsModelDO::getName, reqVO.getName())
                .eqIfPresent(CmsModelDO::getCode, reqVO.getCode())
                .likeIfPresent(CmsModelDO::getTableName, reqVO.getTableName())
                .betweenIfPresent(CmsModelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsModelDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsModelDO::getId));
    }

}