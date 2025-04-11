package cn.iocoder.yudao.module.system.api.dict;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypeDTO;
import cn.iocoder.yudao.module.system.api.dict.dto.CmsDictTypePageDTO;
import jakarta.validation.Valid;

/**
 * 字典类型 API 接口
 *
 * @author 芋道源码
 */
public interface DictTypeApi {

    Long createDictType(@Valid CmsDictTypeDTO createReqVO);

    void updateDictType(@Valid CmsDictTypeDTO updateReqVO);

    void deleteDictType(Long id);


    PageResult<CmsDictTypeDTO> getDictTypePage(@Valid CmsDictTypePageDTO pageReqVO);

    CmsDictTypeDTO getDictType(Long id);
}
