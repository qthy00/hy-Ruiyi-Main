package cn.iocoder.yudao.module.activation.service.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeOpReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeMapper;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 激活码主 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationCodeServiceImpl implements ActivationCodeService {

    @Resource
    private ActivationCodeMapper codeMapper;


    @Override
    public void updateCode(ActivationCodeOpReqVO updateReqVO) {
        // 更新
        ActivationCodeStatusEnum statusEnum = updateReqVO.getIsFrozen() ? ActivationCodeStatusEnum.FROZEN : ActivationCodeStatusEnum.ISSUED;
        codeMapper.updateStatus(updateReqVO.getIds(), statusEnum.getCode());
    }

    @Override
        public void deleteCodeListByIds(List<Long> ids) {
        // 删除
        codeMapper.deleteByIds(ids);
        }


    @Override
    public ActivationCodeDO getCode(Long id) {
        return codeMapper.selectById(id);
    }

    @Override
    public PageResult<ActivationCodeDO> getCodePage(ActivationCodePageReqVO pageReqVO) {
        return codeMapper.selectPage(pageReqVO);
    }

}