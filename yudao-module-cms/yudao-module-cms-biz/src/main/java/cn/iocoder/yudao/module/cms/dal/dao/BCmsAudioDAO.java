package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsAudio;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsAudioMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 13:08
 **/
@Component
@RequiredArgsConstructor
public class BCmsAudioDAO extends ServiceImpl<BCmsAudioMapper, BCmsAudio> {

}
