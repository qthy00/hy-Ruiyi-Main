package cn.iocoder.yudao.module.cms.service.infozone;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.infozone.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infozone.InfoZoneDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.infozone.InfoZoneMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 专区管理 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class InfoZoneServiceImpl implements InfoZoneService {

    @Resource
    private InfoZoneMapper infoZoneMapper;

    @Override
    public Long createInfoZone(InfoZoneSaveReqVO createReqVO) {
        // 插入
        InfoZoneDO infoZone = BeanUtils.toBean(createReqVO, InfoZoneDO.class);
        infoZoneMapper.insert(infoZone);
        // 返回
        return infoZone.getId();
    }

    @Override
    public void updateInfoZone(InfoZoneSaveReqVO updateReqVO) {
        // 校验存在
        validateInfoZoneExists(updateReqVO.getId());
        // 更新
        InfoZoneDO updateObj = BeanUtils.toBean(updateReqVO, InfoZoneDO.class);
        infoZoneMapper.updateById(updateObj);
    }

    @Override
    public void deleteInfoZone(Long id) {
        // 校验存在
        validateInfoZoneExists(id);
        // 删除
        infoZoneMapper.deleteById(id);
    }

    private void validateInfoZoneExists(Long id) {
        if (infoZoneMapper.selectById(id) == null) {
            throw exception(INFO_ZONE_NOT_EXISTS);
        }
    }

    @Override
    public InfoZoneDO getInfoZone(Long id) {
        return infoZoneMapper.selectById(id);
    }

    @Override
    public PageResult<InfoZoneDO> getInfoZonePage(InfoZonePageReqVO pageReqVO) {
        return infoZoneMapper.selectPage(pageReqVO);
    }

}