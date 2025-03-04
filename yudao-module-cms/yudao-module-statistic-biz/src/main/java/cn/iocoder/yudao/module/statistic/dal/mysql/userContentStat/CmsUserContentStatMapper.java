package cn.iocoder.yudao.module.statistic.dal.mysql.userContentStat;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo.*;

/**
 * 后台用户内容统计数据 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsUserContentStatMapper extends BaseMapperX<CmsUserContentStatDO> {

    default PageResult<CmsUserContentStatDO> selectPage(CmsUserContentStatPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsUserContentStatDO>()
                .eqIfPresent(CmsUserContentStatDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsUserContentStatDO::getUserId, reqVO.getUserId())
                .likeIfPresent(CmsUserContentStatDO::getUserName, reqVO.getUserName())
                .eqIfPresent(CmsUserContentStatDO::getDraftTotal, reqVO.getDraftTotal())
                .eqIfPresent(CmsUserContentStatDO::getToPublishTotal, reqVO.getToPublishTotal())
                .eqIfPresent(CmsUserContentStatDO::getPublishedTotal, reqVO.getPublishedTotal())
                .eqIfPresent(CmsUserContentStatDO::getOfflineTotal, reqVO.getOfflineTotal())
                .eqIfPresent(CmsUserContentStatDO::getEditingTotal, reqVO.getEditingTotal())
                .betweenIfPresent(CmsUserContentStatDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsUserContentStatDO::getId));
    }

}