package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.BCmsBookDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.book.BCmsBookMapper;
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
public class BCmsBookDAO extends ServiceImpl<BCmsBookMapper, BCmsBookDO> {
}
