package cn.iocoder.yudao.module.member.service.expconfig;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.ExpConfigSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import jakarta.validation.Valid;

/**
 * 指定行为，获取奖励配置表 Service 接口
 *
 * @author 叶福东
 */
public interface ExpConfigService {

    /**
     * 创建指定行为，获取奖励配置表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createExpConfig(@Valid ExpConfigSaveReqVO createReqVO);

    /**
     * 更新指定行为，获取奖励配置表
     *
     * @param updateReqVO 更新信息
     */
    void updateExpConfig(@Valid ExpConfigSaveReqVO updateReqVO);

    /**
     * 删除指定行为，获取奖励配置表
     *
     * @param id 编号
     */
    void deleteExpConfig(Long id);

    /**
     * 获得指定行为，获取奖励配置表
     *
     * @param id 编号
     * @return 指定行为，获取奖励配置表
     */
    ExpConfigDO getExpConfig(Long id);

    /**
     * 获得指定行为，获取奖励配置表分页
     *
     * @param pageReqVO 分页查询
     * @return 指定行为，获取奖励配置表分页
     */
    PageResult<ExpConfigDO> getExpConfigPage(ExpConfigPageReqVO pageReqVO);

    /**
     * 触发操作项，处理操作项配置等级经验值
     *
     * @param expOpType 操作项类型
     * @param memberId 会员ID
     */
    void triggerExpOperation(String expOpType, Long memberId);
}