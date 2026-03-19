package cn.iocoder.yudao.module.cms.dal.mysql.content.application;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.BCmsApplicationDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 应用程序详情 备份 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsApplicationMapper")
public interface BCmsApplicationMapper extends BaseMapperX<BCmsApplicationDO> {

}