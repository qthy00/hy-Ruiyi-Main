package cn.iocoder.yudao.module.cms.dal.mysql.siteProperty;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.product.api.sku.dto.ProductSkuUpdateStockReqDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;

/**
 * 站点自定义属性 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSitePropertyMapper extends BaseMapperX<CmsSitePropertyDO> {

    default PageResult<CmsSitePropertyDO> selectPage(CmsSitePropertyPageReqVO reqVO) {
        LambdaQueryWrapper<CmsSitePropertyDO> q = new LambdaQueryWrapper<CmsSitePropertyDO>()
                .eq(CmsSitePropertyDO::getSiteId, reqVO.getSiteId())
                .and(StringUtils.isNotEmpty(reqVO.getQuery()), wrapper -> wrapper
                        .like(CmsSitePropertyDO::getPropName, reqVO.getQuery())
                        .or()
                        .like(CmsSitePropertyDO::getPropCode, reqVO.getQuery())
                .orderByDesc(CmsSitePropertyDO::getId));

        return selectPage(reqVO, q);
    }

}