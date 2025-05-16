package cn.iocoder.yudao.module.member.service.deletion;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.member.controller.admin.deletion.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.deletion.MemberDeletionDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.deletion.MemberDeletionMapper;

/**
 * 会员注销日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberDeletionServiceImpl implements MemberDeletionService {

    @Resource
    private MemberDeletionMapper deletionMapper;

    @Override
    public Long createDeletion(MemberDeletionSaveReqVO createReqVO) {
        // 插入
        MemberDeletionDO deletion = BeanUtils.toBean(createReqVO, MemberDeletionDO.class);
        deletionMapper.insert(deletion);
        // 返回
        return deletion.getId();
    }


}