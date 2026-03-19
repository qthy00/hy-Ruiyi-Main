package cn.iocoder.yudao.module.cms.dal.mysql.content.wps;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 办公文档模型 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsWpsMapper")
public interface CmsWpsMapper extends BaseMapperX<CmsWpsDO> {

}