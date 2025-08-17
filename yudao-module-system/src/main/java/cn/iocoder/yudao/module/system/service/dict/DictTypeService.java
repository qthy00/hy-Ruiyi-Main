package cn.iocoder.yudao.module.system.service.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;

import java.util.List;


/**
 * @author Lilia
 * @Description 字典类型 Service 接口
 * @date 2025/8/17 06:38
 **/
public interface DictTypeService {

    /**
     * 创建字典类型
     *
     * @param createReqVO 字典类型信息
     * @return 字典类型编号
     */
    Long createDictType(DictTypeSaveReqVO createReqVO, DictModuleEnum dictModuleEnum, Long siteId);
    default Long createDictType(DictTypeSaveReqVO createReqVO) {
        return createDictType(createReqVO, null, null);
    }
    /**
     * 更新字典类型
     *
     * @param updateReqVO 字典类型信息
     */
    void updateDictType(DictTypeSaveReqVO updateReqVO, DictModuleEnum module, Long siteId);
    default void updateDictType(DictTypeSaveReqVO updateReqVO){
        updateDictType(updateReqVO, null, null);
    }

    /**
     * 删除字典类型
     *
     * @param id 字典类型编号
     */
    void deleteDictType(Long id);

    /**
     * 批量删除字典类型
     *
     * @param ids 字典类型编号列表
     */
    String deleteDictTypeList(List<Long> ids);

    /**
     * 获得字典类型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 字典类型分页列表
     */
    PageResult<DictTypeDO> getDictTypePage(DictTypePageReqVO pageReqVO);

    /**
     * 获得字典类型详情
     *
     * @param id 字典类型编号
     * @return 字典类型
     */
    DictTypeDO getDictType(Long id);
    DictTypeDO getDictType(String dictType, DictModuleEnum module, Long siteId);
    default DictTypeDO getDictType(String dictType) {
        return getDictType(dictType, null, null);
    }
    /**
     * 获得全部字典类型列表
     *
     * @return 字典类型列表
     */
    List<DictTypeDO> getDictTypeListByModule(Integer module, Long siteId);
    default List<DictTypeDO> getDictTypeList(){
        return getDictTypeListByModule(null,null);
    }



}
