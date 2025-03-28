package cn.iocoder.yudao.module.cms.dal.mysql.link;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;

/**
 * 网站友链配置 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsLinkMapper extends BaseMapperX<CmsLinkDO> {

    default PageResult<CmsLinkDO> selectPage(CmsLinkPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsLinkDO>()
                .eqIfPresent(CmsLinkDO::getGroupId, reqVO.getGroupId())
                .likeIfPresent(CmsLinkDO::getName, reqVO.getName())
                .orderByAsc(CmsLinkDO::getSortFlag));
    }

}