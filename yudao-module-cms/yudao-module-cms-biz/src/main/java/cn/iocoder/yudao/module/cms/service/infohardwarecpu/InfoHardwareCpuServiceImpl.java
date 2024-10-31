package cn.iocoder.yudao.module.cms.service.infohardwarecpu;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu.InfoHardwareCpuDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.infohardwarecpu.InfoHardwareCpuMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * CPU信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class InfoHardwareCpuServiceImpl implements InfoHardwareCpuService {

    @Resource
    private InfoHardwareCpuMapper infoHardwareCpuMapper;

    @Override
    public Integer createInfoHardwareCpu(InfoHardwareCpuSaveReqVO createReqVO) {
        // 插入
        InfoHardwareCpuDO infoHardwareCpu = BeanUtils.toBean(createReqVO, InfoHardwareCpuDO.class);
        // 数组转换成字符串
        List<String> memoryFrequency = createReqVO.getMemoryFrequency();
        String string = String.join(",", memoryFrequency);
        infoHardwareCpu.setMemoryFrequency(string);
        infoHardwareCpuMapper.insert(infoHardwareCpu);
        // 返回
        return infoHardwareCpu.getId();
    }

    @Override
    public void updateInfoHardwareCpu(InfoHardwareCpuSaveReqVO updateReqVO) {
        // 校验存在
        validateInfoHardwareCpuExists(updateReqVO.getId());

        // 更新
        InfoHardwareCpuDO updateObj = BeanUtils.toBean(updateReqVO, InfoHardwareCpuDO.class);
        // 数组转换成字符串
        if(!"".equals(updateReqVO.getMemoryFrequency())){
            List<String> memoryFrequency = updateReqVO.getMemoryFrequency();
            String string = String.join(",", memoryFrequency);
            updateObj.setMemoryFrequency(string);
        }


        infoHardwareCpuMapper.updateById(updateObj);
    }

    @Override
    public void deleteInfoHardwareCpu(Integer id) {
        // 校验存在
        validateInfoHardwareCpuExists(id);
        // 删除
        infoHardwareCpuMapper.deleteById(id);
    }

    private void validateInfoHardwareCpuExists(Integer id) {
        if (infoHardwareCpuMapper.selectById(id) == null) {
            throw exception(INFO_HARDWARE_CPU_NOT_EXISTS);
        }
    }

    @Override
    public InfoHardwareCpuRespVO getInfoHardwareCpu(Integer id) {

        InfoHardwareCpuDO hardwareCpuDO = infoHardwareCpuMapper.selectById(id);
        InfoHardwareCpuRespVO respVO = BeanUtils.toBean(hardwareCpuDO, InfoHardwareCpuRespVO.class);
        String[] strArray = hardwareCpuDO.getMemoryFrequency().split(",");
        // 将数组转换为 List
        List<String> stringList = Arrays.asList(strArray);
        respVO.setMemoryFrequency(stringList);
        return respVO;
    }

    @Override
    public PageResult<InfoHardwareCpuDO> getInfoHardwareCpuPage(InfoHardwareCpuPageReqVO pageReqVO) {
        return infoHardwareCpuMapper.selectPage(pageReqVO);
    }

}