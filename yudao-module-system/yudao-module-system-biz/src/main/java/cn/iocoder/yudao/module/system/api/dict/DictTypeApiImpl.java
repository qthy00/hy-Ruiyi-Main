package cn.iocoder.yudao.module.system.api.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypeDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypePageDTO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.service.dict.DictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 字典数据 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class DictTypeApiImpl implements DictTypeApi {

    @Resource
    private DictTypeService dictTypeService;


    @Override
    public Long createDictType(CmsDictTypeDTO createReqVO) {
        return dictTypeService.createDictType(createReqVO);
    }

    @Override
    public void updateDictType(CmsDictTypeDTO updateReqVO) {
        dictTypeService.updateDictType(updateReqVO);
    }

    @Override
    public void deleteDictType(Long id) {
        dictTypeService.deleteDictType(id);
    }

    @Override
    public PageResult<CmsDictTypeDTO> getDictTypePage(CmsDictTypePageDTO pageReqVO) {
        DictTypePageReqVO reqVO = BeanUtils.toBean(pageReqVO, DictTypePageReqVO.class);
        PageResult<DictTypeDO> page = dictTypeService.getDictTypePage(reqVO);
        return BeanUtils.toBean(page, CmsDictTypeDTO.class);
    }

    @Override
    public CmsDictTypeDTO getDictType(Long id) {
        DictTypeDO dictType = dictTypeService.getDictType(id);
        return BeanUtils.toBean(dictType, CmsDictTypeDTO.class);
    }
}
