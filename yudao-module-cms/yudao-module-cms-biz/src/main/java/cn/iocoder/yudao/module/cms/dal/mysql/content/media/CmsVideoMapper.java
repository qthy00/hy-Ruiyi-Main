package cn.iocoder.yudao.module.cms.dal.mysql.content.media;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 视频 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsVideoMapper")
public interface CmsVideoMapper extends BaseMapperX<CmsVideoDO> {


}