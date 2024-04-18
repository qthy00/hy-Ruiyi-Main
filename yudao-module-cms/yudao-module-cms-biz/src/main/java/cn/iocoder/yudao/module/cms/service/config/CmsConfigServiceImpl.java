package cn.iocoder.yudao.module.cms.service.config;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsConfigDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsConfigMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 网站基础设置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsConfigServiceImpl implements CmsConfigService {

    @Resource
    private CmsConfigMapper cmsConfigMapper;


    @Override
    public void updateConfig(CmsConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateConfigExists(updateReqVO.getId());
        // 更新
        CmsConfigDO updateObj = BeanUtils.toBean(updateReqVO, CmsConfigDO.class);
        cmsConfigMapper.updateById(updateObj);
    }


    private void validateConfigExists(Integer id) {
        if (cmsConfigMapper.selectById(id) == null) {
            throw exception(CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public CmsConfigDO getConfig(Long siteId) {
        CmsConfigDO configDO = cmsConfigMapper.selectOne(CmsConfigDO::getSiteId, siteId);
        //无查询结果时向数据库插入一条数据
        if(configDO == null){
            configDO = new CmsConfigDO();
            configDO.setSiteId(siteId);
            cmsConfigMapper.insert(configDO);
        }
        return configDO;
    }


}