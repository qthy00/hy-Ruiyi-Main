package cn.iocoder.yudao.module.cms.dal.mysql.site;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;

/**
 * 网站管理 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsSiteMapper extends BaseMapperX<CmsSiteDO> {

    default PageResult<CmsSiteDO> selectPage(CmsSitePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSiteDO>()
                .likeIfPresent(CmsSiteDO::getName, reqVO.getName())
//                .eqIfPresent(CmsSiteDO::getStatus, reqVO.getStatus())
//                .betweenIfPresent(CmsSiteDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSiteDO::getId));
    }

}