package cn.iocoder.yudao.module.cms.service.advertisement;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 广告 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsAdvertisementServiceImpl implements CmsAdvertisementService {

    @Resource
    private CmsAdvertisementMapper advertisementMapper;

    @Override
    public Long createAdvertisement(CmsAdvertisementSaveReqVO createReqVO) {
        // 插入
        CmsAdvertisementDO advertisement = BeanUtils.toBean(createReqVO, CmsAdvertisementDO.class);
        advertisementMapper.insert(advertisement);
        // 返回
        return advertisement.getId();
    }

    @Override
    public void updateAdvertisement(CmsAdvertisementSaveReqVO updateReqVO) {
        // 校验存在
        validateAdvertisementExists(updateReqVO.getId());
        // 更新
        CmsAdvertisementDO updateObj = BeanUtils.toBean(updateReqVO, CmsAdvertisementDO.class);
        advertisementMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdvertisement(Long id) {
        // 校验存在
        validateAdvertisementExists(id);
        // 删除
        advertisementMapper.deleteById(id);
    }

    @Override
    public void removeByAdSpaceId(Long adSpaceId) {
        advertisementMapper.delete(CmsAdvertisementDO::getAdSpaceId, adSpaceId);
    }

    private void validateAdvertisementExists(Long id) {
        if (advertisementMapper.selectById(id) == null) {
            throw exception(ADVERTISEMENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsAdvertisementDO getAdvertisement(Long id) {
        return advertisementMapper.selectById(id);
    }

    @Override
    public PageResult<CmsAdvertisementDO> getAdvertisementPage(CmsAdvertisementPageReqVO pageReqVO) {
        return advertisementMapper.selectPage(pageReqVO);
    }

}