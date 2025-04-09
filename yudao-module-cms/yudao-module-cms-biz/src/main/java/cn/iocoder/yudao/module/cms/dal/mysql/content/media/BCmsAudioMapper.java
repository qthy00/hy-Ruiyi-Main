package cn.iocoder.yudao.module.cms.dal.mysql.content.media;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsAudio;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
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