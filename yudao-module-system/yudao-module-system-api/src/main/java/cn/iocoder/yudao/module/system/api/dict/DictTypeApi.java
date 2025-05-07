package cn.iocoder.yudao.module.system.api.dict;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypePageDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.DictTypeSimpleDTO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 字典类型 API 接口
 *
 * @author 芋道源码
 */
public interface DictTypeApi {

    Long createDictType(@Valid DictTypeDTO createReqVO);

    void updateDictType(@Valid DictTypeDTO updateReqVO);

    void deleteDictType(Long id);


    PageResult<DictTypeDTO> getDictTypePage(@Valid DictTypePageDTO pageReqVO);

    DictTypeDTO getDictType(Long id);

    List<DictTypeSimpleDTO> getDictTypeListByModule(Integer module, Long siteId);
}
