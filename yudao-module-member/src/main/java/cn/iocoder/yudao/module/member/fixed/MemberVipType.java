package cn.iocoder.yudao.module.member.fixed;

import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/4 19:01
 **/
@Component(FixedDictType.BEAN_PREFIX + MemberVipType.TYPE)
public class MemberVipType extends FixedDictType {

    public static final String TYPE = "member_vip_type";

    public static final String FREE = "免费"; // 免费

    public static final String MONTHLY = "月度会员"; // 月费

    public static final String QUARTER = "季度会员"; // 季费

    public static final String ANNUAL = "年度会员"; // 年费

    public static final String FOREVER = "永久会员"; // 年费

    public static final String CUSTOM = "自定义"; // 自定义


    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public MemberVipType() {
        super(TYPE, "会员VIP类型");
        super.addDictData(FREE, "0", 1);
        super.addDictData(MONTHLY, "1", 2);
        super.addDictData(QUARTER, "2", 3);
        super.addDictData(ANNUAL, "3", 4);
        super.addDictData(FOREVER, "4", 5);
        super.addDictData(CUSTOM, "5", 6);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }

    public static Map<Integer, DictDataRespDTO> getDictMap() {
        Map<Integer, DictDataRespDTO> map = new HashMap<>();
        List<DictDataRespDTO> dictDataList = dictDataApi.getDictDataList(TYPE);
        dictDataList.forEach(dictData ->
                map.put(Integer.valueOf(dictData.getValue()), dictData));
        return map;
    }

    public static Integer getDefaultVipType() {
        return Integer.valueOf(dictDataApi.getDictData(TYPE, FREE).getValue());
    }

    public static DictDataRespDTO getDataByValue(Integer value) {
        DictDataRespDTO dictData = dictDataApi.getDictData(TYPE, value.toString());
        if(dictData == null){
            dictData = dictDataApi.getDictData(TYPE, FREE);
        }
        if(dictData == null){
            dictData = new DictDataRespDTO();
            dictData.setLabel(FREE);
            dictData.setValue("0");
        }
        return dictData;
    }

}
