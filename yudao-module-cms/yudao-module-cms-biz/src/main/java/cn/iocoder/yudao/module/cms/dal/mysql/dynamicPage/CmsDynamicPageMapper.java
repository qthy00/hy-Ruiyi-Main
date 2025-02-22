package cn.iocoder.yudao.module.cms.dal.mysql.dynamicPage;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.dynamicPage.CmsDynamicPageDO;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.dynamicPage.vo.*;

/**
 * 动态页面 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsDynamicPageMapper extends BaseMapperX<CmsDynamicPageDO> {

    default PageResult<CmsDynamicPageDO> selectPage(CmsDynamicPagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsDynamicPageDO>()
                .eqIfPresent(CmsDynamicPageDO::getSiteId, reqVO.getSiteId())
                .and(StringUtils.isNotEmpty(reqVO.getQuery()), wrapper -> wrapper
                        .like(CmsDynamicPageDO::getCode, reqVO.getQuery())
                        .or().like(CmsDynamicPageDO::getName, reqVO.getQuery())
                        .or().like(CmsDynamicPageDO::getPath, reqVO.getQuery())
                )
                .orderByDesc(CmsDynamicPageDO::getId));
    }

    default Long selectCount(CmsDynamicPageDO reqVO) {
        return selectCount(new LambdaQueryWrapperX<CmsDynamicPageDO>()
                .and(wrapper -> wrapper
                        .eq(CmsDynamicPageDO::getPath, reqVO.getPath())
                        .or()
                        .eq(CmsDynamicPageDO::getCode, reqVO.getCode()))
                .ne(IdUtils.validate(reqVO.getId()), CmsDynamicPageDO::getId, reqVO.getId()));
    }

}