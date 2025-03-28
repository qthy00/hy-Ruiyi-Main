package cn.iocoder.yudao.module.cms.dal.mysql.link;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;

/**
 * 友链分组 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsLinkGroupMapper extends BaseMapperX<CmsLinkGroupDO> {

    default PageResult<CmsLinkGroupDO> selectPage(CmsLinkGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsLinkGroupDO>()
                .eqIfPresent(CmsLinkGroupDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsLinkGroupDO::getName, reqVO.getName())
                .eqIfPresent(CmsLinkGroupDO::getCode, reqVO.getCode())
                .orderByAsc(CmsLinkGroupDO::getSortFlag));
    }

}