package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.BCmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.application.BCmsApplicationMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:49
 **/
@Component
@RequiredArgsConstructor
public class BCmsApplicationDAO extends ServiceImpl<BCmsApplicationMapper, BCmsApplicationDO> {
}
