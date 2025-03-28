package cn.iocoder.yudao.module.cms.dal.mysql.media;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.BCmsAudio;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 音频 Mapper
 *
 * @author Lilia
 */
@Mapper
@Component("bCmsAudioMapper")
public interface BCmsAudioMapper extends BaseMapper<BCmsAudio> {

}