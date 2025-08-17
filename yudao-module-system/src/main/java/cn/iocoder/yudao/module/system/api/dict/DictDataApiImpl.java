package cn.iocoder.yudao.module.system.api.dict;

import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictDataDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import cn.iocoder.yudao.module.system.service.dict.DictDataService;
import cn.iocoder.yudao.module.system.service.dict.DictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 字典数据 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class DictDataApiImpl implements DictDataApi {

    @Resource
    private DictDataService dictDataService;

    @Resource
    private DictTypeService dictTypeService;

    @Override
    public void validateDictDataList(String dictType, Collection<String> values) {
        dictDataService.validateDictDataList(dictType, values);
    }

    @Override
    public DictDataRespDTO getDictData(String dictType, String value, DictModuleEnum module, Long siteId) {
        DictTypeDO dict = dictTypeService.getDictType(dictType, module, siteId);
        if(dict == null){
            return null;
        }
        DictDataDO dictData = dictDataService.getDictData(dict.getId(), value);
        return BeanUtils.toBean(dictData, DictDataRespDTO.class);
    }

    @Override
    public List<DictDataRespDTO> getDictDataList(String dictType, DictModuleEnum module, Long siteId) {
        DictTypeDO dict = dictTypeService.getDictType(dictType, module, siteId);
        if (dict == null) {
            return List.of();
        }
        List<DictDataDO> list = dictDataService.getDictDataListByDictId(dict.getId());
        return BeanUtils.toBean(list, DictDataRespDTO.class);
    }

    @Override
    public <T> void decode(String type, List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        Map<String, String> map = this.getDictDataList(type).stream()
                .collect(Collectors.toMap(DictDataRespDTO::getValue, DictDataRespDTO::getLabel));
        list.forEach(dt -> {
            String dictValue = getter.apply(dt);
            setter.accept(dt, map.getOrDefault(dictValue, dictValue));
        });
    }

    @Override
    public Map<String, String> getDictDataMap(String dictType, DictModuleEnum module, Long siteId) {
        DictTypeDO dict = dictTypeService.getDictType(dictType, module, siteId);
        if(dict == null){
            return Map.of();
        }
        List<DictDataDO> list = dictDataService.getDictDataListByDictId(dict.getId());
        return list.stream().collect(Collectors.toMap(DictDataDO::getValue, DictDataDO::getLabel));
    }

}
