package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.BCmsCodeDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.code.BCmsCodeMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/28 17:55
 **/
@Component
@RequiredArgsConstructor
public class BCmsCodeDAO extends ServiceImpl<BCmsCodeMapper, BCmsCodeDO> {
}
