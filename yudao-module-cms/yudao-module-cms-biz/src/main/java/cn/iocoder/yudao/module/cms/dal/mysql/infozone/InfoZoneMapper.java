package cn.iocoder.yudao.module.cms.dal.mysql.infozone;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.infozone.InfoZoneDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.infozone.vo.*;

/**
 * 专区管理 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface InfoZoneMapper extends BaseMapperX<InfoZoneDO> {

    default PageResult<InfoZoneDO> selectPage(InfoZonePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InfoZoneDO>()
                .likeIfPresent(InfoZoneDO::getLinkId, reqVO.getLinkId())
                .likeIfPresent(InfoZoneDO::getName, reqVO.getName())
                .eqIfPresent(InfoZoneDO::getIsChecked, reqVO.getIsChecked())
                .eqIfPresent(InfoZoneDO::getIsOpenComment, reqVO.getIsOpenComment())
                .eqIfPresent(InfoZoneDO::getIsOpenContribute, reqVO.getIsOpenContribute())
                .eqIfPresent(InfoZoneDO::getStatus, reqVO.getStatus())
                .orderByDesc(InfoZoneDO::getId));
    }

}