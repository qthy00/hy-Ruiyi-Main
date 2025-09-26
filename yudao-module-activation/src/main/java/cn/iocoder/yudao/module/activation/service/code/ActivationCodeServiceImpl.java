package cn.iocoder.yudao.module.activation.service.code;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.*;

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
    public Long createCode(ActivationCodeSaveReqVO createReqVO) {
        // 插入
        ActivationCodeDO code = BeanUtils.toBean(createReqVO, ActivationCodeDO.class);
        codeMapper.insert(code);

        // 返回
        return code.getId();
    }

    @Override
    public void updateCode(ActivationCodeSaveReqVO updateReqVO) {
        // 校验存在
        validateCodeExists(updateReqVO.getId());
        // 更新
        ActivationCodeDO updateObj = BeanUtils.toBean(updateReqVO, ActivationCodeDO.class);
        codeMapper.updateById(updateObj);
    }

    @Override
    public void deleteCode(Long id) {
        // 校验存在
        validateCodeExists(id);
        // 删除
        codeMapper.deleteById(id);
    }

    @Override
        public void deleteCodeListByIds(List<Long> ids) {
        // 删除
        codeMapper.deleteByIds(ids);
        }


    private void validateCodeExists(Long id) {
        if (codeMapper.selectById(id) == null) {
            throw exception(ACTIVATION_CODE_NOT_EXISTS);
        }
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