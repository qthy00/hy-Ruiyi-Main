package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.CmsVideoPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsVideo;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视频 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface BCmsVideoMapper extends BaseMapperX<BCmsVideo> {

}