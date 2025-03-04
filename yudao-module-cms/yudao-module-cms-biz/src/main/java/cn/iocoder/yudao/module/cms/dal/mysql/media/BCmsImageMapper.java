package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.CmsImagePageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图片 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface BCmsImageMapper extends BaseMapperX<BCmsImage> {

}