package cn.iocoder.yudao.module.cms.dal.mysql.content.media;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsVideo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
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