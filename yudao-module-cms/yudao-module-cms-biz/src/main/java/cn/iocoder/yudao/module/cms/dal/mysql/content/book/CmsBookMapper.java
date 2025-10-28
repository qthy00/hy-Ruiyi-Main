package cn.iocoder.yudao.module.cms.dal.mysql.content.book;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 图书模型 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsBookMapper")
public interface CmsBookMapper extends BaseMapperX<CmsBookDO> {

}