package cn.iocoder.yudao.module.cms.dal.mysql.content.tools;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.BCmsToolsDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;


/**
 * 工具模型 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsToolsMapper")
public interface BCmsToolsMapper extends BaseMapperX<BCmsToolsDO> {

}