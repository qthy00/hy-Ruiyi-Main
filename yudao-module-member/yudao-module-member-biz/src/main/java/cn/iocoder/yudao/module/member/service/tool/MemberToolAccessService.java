package cn.iocoder.yudao.module.member.service.tool;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户工具访问记录 Service 接口
 *
 * @author Lilia
 */
public interface MemberToolAccessService {

    /**
     * 创建用户工具访问记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createToolAccess(@Valid MemberToolAccessSaveReqVO createReqVO);

    /**
     * 更新用户工具访问记录
     *
     * @param updateReqVO 更新信息
     */
    void updateToolAccess(@Valid MemberToolAccessSaveReqVO updateReqVO);
    void updateToolAccessByPaid(Long toolId, Long userId, Long siteId, Integer quantity);

    /**
     * 删除用户工具访问记录
     *
     * @param id 编号
     */
    void deleteToolAccess(Long id);

    /**
     * 获得用户工具访问记录
     *
     * @param id 编号
     * @return 用户工具访问记录
     */
    MemberToolAccessDO getToolAccess(Long id);
    MemberToolAccessRespVO getToolAccess(Long toolId, Long userId, Long siteId);

    /**
     * 获得用户工具访问记录分页
     *
     * @param pageReqVO 分页查询
     * @return 用户工具访问记录分页
     */
    PageResult<MemberToolAccessDO> getToolAccessPage(MemberToolAccessPageReqVO pageReqVO);

}