package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.CmsVideoPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsVideo;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 视频 Mapper
 *
 * @author Lilia
 */
@Mapper
@Component("bCmsVideoMapper")
public interface BCmsVideoMapper extends BaseMapper<BCmsVideo> {

}