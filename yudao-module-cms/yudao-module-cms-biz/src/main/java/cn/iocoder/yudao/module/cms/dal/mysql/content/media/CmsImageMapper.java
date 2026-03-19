package cn.iocoder.yudao.module.cms.dal.mysql.content.media;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 图片 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsImageMapper")
public interface CmsImageMapper extends BaseMapperX<CmsImageDO> {


}