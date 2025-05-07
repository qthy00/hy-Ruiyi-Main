package cn.iocoder.yudao.module.system.api.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypePageDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeSimpleDTO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.service.dict.DictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public Long createDictType(DictTypeDTO createReqVO) {
        return dictTypeService.createDictType(createReqVO);
    }

    @Override
    public void updateDictType(DictTypeDTO updateReqVO) {
        dictTypeService.updateDictType(updateReqVO);
    }

    @Override
    public void deleteDictType(Long id) {
        dictTypeService.deleteDictType(id);
    }

    @Override
    public PageResult<DictTypeDTO> getDictTypePage(DictTypePageDTO pageReqVO) {
        DictTypePageReqVO reqVO = BeanUtils.toBean(pageReqVO, DictTypePageReqVO.class);
        PageResult<DictTypeDO> page = dictTypeService.getDictTypePage(reqVO);
        return BeanUtils.toBean(page, DictTypeDTO.class);
    }

    @Override
    public DictTypeDTO getDictType(Long id) {
        DictTypeDO dictType = dictTypeService.getDictType(id);
        return BeanUtils.toBean(dictType, DictTypeDTO.class);
    }

    @Override
    public List<DictTypeSimpleDTO> getDictTypeListByModule(Integer module, Long siteId) {
        List<DictTypeDO> list = dictTypeService.getDictTypeListByModule(module, siteId);
        return BeanUtils.toBean(list, DictTypeSimpleDTO.class);
    }
}
