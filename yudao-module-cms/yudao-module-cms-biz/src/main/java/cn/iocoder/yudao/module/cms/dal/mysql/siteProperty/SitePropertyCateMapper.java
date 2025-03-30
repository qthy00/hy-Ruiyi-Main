package cn.iocoder.yudao.module.cms.dal.mysql.siteProperty;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.SitePropertyCateDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;

/**
 * 站点属性分类 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SitePropertyCateMapper extends BaseMapperX<SitePropertyCateDO> {

}