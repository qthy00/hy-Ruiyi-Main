package cn.iocoder.yudao.module.activation.service.code;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 激活码主 Service 接口
 *
 * @author Lilia
 */
public interface ActivationCodeService {

    /**
     * 创建激活码主
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCode(@Valid ActivationCodeSaveReqVO createReqVO);

    /**
     * 更新激活码主
     *
     * @param updateReqVO 更新信息
     */
    void updateCode(@Valid ActivationCodeSaveReqVO updateReqVO);

    /**
     * 删除激活码主
     *
     * @param id 编号
     */
    void deleteCode(Long id);

    /**
    * 批量删除激活码主
    *
    * @param ids 编号
    */
    void deleteCodeListByIds(List<Long> ids);

    /**
     * 获得激活码主
     *
     * @param id 编号
     * @return 激活码主
     */
    ActivationCodeDO getCode(Long id);

    /**
     * 获得激活码主分页
     *
     * @param pageReqVO 分页查询
     * @return 激活码主分页
     */
    PageResult<ActivationCodeDO> getCodePage(ActivationCodePageReqVO pageReqVO);

}