package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.CmsImagePageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 图片 Mapper
 *
 * @author Lilia
 */
@Mapper
@Component("bCmsImageMapper")
public interface BCmsImageMapper extends BaseMapper<BCmsImage> {

}