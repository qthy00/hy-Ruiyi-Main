package cn.iocoder.yudao.module.member.service.securityScoreConfig;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.securityScoreConfig.SecurityScoreConfigDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 账户安全等级分值配置 Service 接口
 *
 * @author Lilia
 */
public interface SecurityScoreConfigService {

    /**
     * 创建账户安全等级分值配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSecurityScoreConfig(@Valid SecurityScoreConfigSaveReqVO createReqVO);

    /**
     * 更新账户安全等级分值配置
     *
     * @param updateReqVO 更新信息
     */
    void updateSecurityScoreConfig(@Valid SecurityScoreConfigSaveReqVO updateReqVO);

    /**
     * 删除账户安全等级分值配置
     *
     * @param id 编号
     */
    void deleteSecurityScoreConfig(Long id);

    /**
     * 获得账户安全等级分值配置
     *
     * @param id 编号
     * @return 账户安全等级分值配置
     */
    SecurityScoreConfigDO getSecurityScoreConfig(Long id);

    /**
     * 获得账户安全等级分值配置分页
     *
     * @param pageReqVO 分页查询
     * @return 账户安全等级分值配置分页
     */
    PageResult<SecurityScoreConfigDO> getSecurityScoreConfigPage(SecurityScoreConfigPageReqVO pageReqVO);

}