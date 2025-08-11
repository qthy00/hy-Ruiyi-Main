package cn.iocoder.yudao.framework.common.biz.system.dict;

import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;

import java.util.List;


/**
 * @author Lilia
 * @Description 字典数据 API 接口
 * @date 2025/8/10 10:38
 **/
public interface DictDataCommonApi {

    /**
     * 获得指定字典类型的字典数据列表
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     */
    List<DictDataRespDTO> getDictDataList(String dictType);

}
