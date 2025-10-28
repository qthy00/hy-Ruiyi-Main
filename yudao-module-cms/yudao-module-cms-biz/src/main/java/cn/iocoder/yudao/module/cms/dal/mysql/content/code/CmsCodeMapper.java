package cn.iocoder.yudao.module.cms.dal.mysql.content.code;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 开发源码 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsCodeMapper")
public interface CmsCodeMapper extends BaseMapperX<CmsCodeDO> {

}