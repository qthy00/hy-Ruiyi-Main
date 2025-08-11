package cn.iocoder.yudao.module.member.service.deletion;

import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.deletion.vo.*;

/**
 * 会员注销日志 Service 接口
 *
 * @author Lilia
 */
public interface MemberDeletionService {

    /**
     * 创建会员注销日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDeletion(@Valid MemberDeletionSaveReqVO createReqVO);


}