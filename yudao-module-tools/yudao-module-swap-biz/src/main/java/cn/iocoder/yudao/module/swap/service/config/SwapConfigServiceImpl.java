package cn.iocoder.yudao.module.swap.service.config;

import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import cn.iocoder.yudao.module.swap.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.config.SwapConfigMapper;

/**
 * 交易中心配置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapConfigServiceImpl implements SwapConfigService {

    @Resource
    private SwapConfigMapper swapConfigMapper;


    @Override
    public void saveSwapConfig(SwapConfigSaveReqVO createReqVO) {
        // 存在，则进行更新
        SwapConfigDO dbConfig = getTradeConfig(createReqVO.getSiteId());
        SwapConfigDO configDO = BeanUtils.toBean(createReqVO, SwapConfigDO.class);
        if (dbConfig != null) {
            configDO.setId(dbConfig.getId());
            swapConfigMapper.updateById(dbConfig);
            return;
        }
        // 不存在，则进行插入
        swapConfigMapper.insert(configDO);
    }

    @Override
    public SwapConfigDO getTradeConfig(Long siteId) {
        List<SwapConfigDO> list = swapConfigMapper.selectList(SwapConfigDO::getSiteId, siteId);
        return CollectionUtils.getFirst(list);
    }
}