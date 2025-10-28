package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD.BCms3dModelDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.threeD.BCms3dModelMapper;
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
public class BCms3dModelDAO extends ServiceImpl<BCms3dModelMapper, BCms3dModelDO> {
}
