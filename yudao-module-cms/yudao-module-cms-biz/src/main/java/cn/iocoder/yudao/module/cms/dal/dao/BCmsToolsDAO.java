package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.BCmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.tools.BCmsToolsMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:22
 **/
@Component
@RequiredArgsConstructor
public class BCmsToolsDAO extends ServiceImpl<BCmsToolsMapper, BCmsToolsDO> {
}
