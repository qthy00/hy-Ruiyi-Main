package cn.iocoder.yudao.module.cms.dal.mysql.content.code;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.BCmsCodeDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 开发源码 备份 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsCodeMapper")
public interface BCmsCodeMapper extends BaseMapperX<BCmsCodeDO> {

}