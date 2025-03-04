package cn.iocoder.yudao.module.statistic.dal.mysql.catalogContentStat;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat.vo.*;

/**
 * 栏目内容统计数据 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsCatalogContentStatMapper extends BaseMapperX<CmsCatalogContentStatDO> {

    default PageResult<CmsCatalogContentStatDO> selectPage(CmsCatalogContentStatPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsCatalogContentStatDO>()
                .eqIfPresent(CmsCatalogContentStatDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsCatalogContentStatDO::getDraftTotal, reqVO.getDraftTotal())
                .eqIfPresent(CmsCatalogContentStatDO::getToPublishTotal, reqVO.getToPublishTotal())
                .eqIfPresent(CmsCatalogContentStatDO::getPublishedTotal, reqVO.getPublishedTotal())
                .eqIfPresent(CmsCatalogContentStatDO::getOfflineTotal, reqVO.getOfflineTotal())
                .eqIfPresent(CmsCatalogContentStatDO::getEditingTotal, reqVO.getEditingTotal())
                .betweenIfPresent(CmsCatalogContentStatDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsCatalogContentStatDO::getCatalogId));
    }

}