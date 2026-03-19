package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsImageMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 13:10
 **/
@Component
@RequiredArgsConstructor
public class BCmsImageDAO extends ServiceImpl<BCmsImageMapper, BCmsImage> {

}
