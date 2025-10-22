package cn.iocoder.yudao.module.activation.service.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchPageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchRespVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeBatchDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 激活码批次 Service 接口
 *
 * @author Lilia
 */
public interface ActivationCodeBatchService {

    /**
     * 创建激活码批次
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCodeBatch(@Valid ActivationCodeBatchSaveReqVO createReqVO, Long userId);

    /**
     * 删除激活码批次
     *
     * @param id 编号
     */
    void deleteCodeBatch(Long id);

    /**
    * 批量删除激活码批次
    *
    * @param ids 编号
    */
    void deleteCodeBatchListByIds(List<Long> ids);

    /**
     * 获得激活码批次
     *
     * @param id 编号
     * @return 激活码批次
     */
    ActivationCodeBatchDO getCodeBatch(Long id);

    /**
     * 获得激活码批次分页
     *
     * @param pageReqVO 分页查询
     * @return 激活码批次分页
     */
    PageResult<ActivationCodeBatchDO> getCodeBatchPage(ActivationCodeBatchPageReqVO pageReqVO);

    PageResult<ActivationCodeBatchRespVO> getCodeBatchPageList(ActivationCodeBatchPageReqVO pageReqVO);
}