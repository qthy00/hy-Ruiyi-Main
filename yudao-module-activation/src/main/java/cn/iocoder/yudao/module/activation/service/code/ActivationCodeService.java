package cn.iocoder.yudao.module.activation.service.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeOpReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.controller.app.vo.ActivationCodeActivateReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 激活码主 Service 接口
 *
 * @author Lilia
 */
public interface ActivationCodeService {

    /**
     * 更新激活码主
     *
     * @param updateReqVO 更新信息
     */
    void updateCode(@Valid ActivationCodeOpReqVO updateReqVO);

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
    ActivationCodeDO checkCodeValid(@NotEmpty String code);
    /**
     * 获得激活码主分页
     *
     * @param pageReqVO 分页查询
     * @return 激活码主分页
     */
    PageResult<ActivationCodeDO> getCodePage(ActivationCodePageReqVO pageReqVO);
    List<ActivationCodeDO> getCodeListByActivatedUser(Long userId);

    /**
     * 激活码激活使用
     *
     * @param reqVO
     */
    void activate(@Valid ActivationCodeActivateReqVO reqVO);


    void invalidCode(List<Long> ids);
}