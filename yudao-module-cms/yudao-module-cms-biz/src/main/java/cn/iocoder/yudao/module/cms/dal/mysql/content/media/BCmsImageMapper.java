package cn.iocoder.yudao.module.cms.dal.mysql.content.media;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsImage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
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