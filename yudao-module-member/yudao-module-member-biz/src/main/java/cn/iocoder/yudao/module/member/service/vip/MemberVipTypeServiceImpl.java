package cn.iocoder.yudao.module.member.service.vip;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.vip.MemberVipTypeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 会员VIP类型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberVipTypeServiceImpl implements MemberVipTypeService {

    @Resource
    private MemberVipTypeMapper vipTypeMapper;

    @Override
    public Long createVipType(MemberVipTypeSaveReqVO createReqVO) {
        // 插入
        MemberVipTypeDO vipType = BeanUtils.toBean(createReqVO, MemberVipTypeDO.class);
        vipTypeMapper.insert(vipType);
        // 返回
        return vipType.getId();
    }

    @Override
    public void updateVipType(MemberVipTypeSaveReqVO updateReqVO) {
        // 校验存在
        validateVipTypeExists(updateReqVO.getId());
        // 更新
        MemberVipTypeDO updateObj = BeanUtils.toBean(updateReqVO, MemberVipTypeDO.class);
        vipTypeMapper.updateById(updateObj);
    }

    @Override
    public void deleteVipType(Long id) {
        // 校验存在
        validateVipTypeExists(id);
        // 删除
        vipTypeMapper.deleteById(id);
    }

    private void validateVipTypeExists(Long id) {
        if (vipTypeMapper.selectById(id) == null) {
            throw exception(MEMBER_VIP_TYPE_NOT_EXISTS);
        }
    }

    @Override
    public MemberVipTypeDO getVipType(Long id) {
        return vipTypeMapper.selectById(id);
    }

    @Override
    public PageResult<MemberVipTypeDO> getVipTypePage(MemberVipTypePageReqVO pageReqVO) {
        return vipTypeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MemberVipTypeDO> getVipTypeList(Long siteId) {
        return vipTypeMapper.selectList(MemberVipTypeDO::getSiteId, siteId);
    }

}