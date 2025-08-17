package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.hutool.core.util.NumberUtil;
import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.apache.commons.lang3.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.number.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getCurrentSite;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 18:18
 **/
@Component(FixedDictType.BEAN_PREFIX + ContentAttribute.TYPE)
public class ContentAttribute extends FixedDictType {

    public static final String TYPE = "cms_content_attribute";

    public static final String IMAGE = "image"; // 图片

    public static final String VIDEO = "video"; // 视频

    public static final String ATTACH = "attach"; // 附件

    public static final String HOT = "hot"; // 热点

    public static final String RECOMMEND = "recommend";
    // 推荐
    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);


    public ContentAttribute() {
        super(TYPE, "内容属性");
        super.addDictData("图片", IMAGE, 1, "1");
        super.addDictData("视频", VIDEO, 2, "2");
        super.addDictData("附件", ATTACH, 3, "4");
        super.addDictData("热点", HOT, 4, "8");
        super.addDictData("推荐", RECOMMEND, 5, "16");
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }

    /**
     * 附加指定属性
     *
     * @param sourceAttr
     * @param appcenAttr
     * @return
     */
    public static int append(int sourceAttr, int appcenAttr) {
        if (sourceAttr == 0) {
            return appcenAttr;
        } else {
            if ((sourceAttr & appcenAttr) == appcenAttr) {
                return sourceAttr; // 已经包含
            }
            return (sourceAttr & ~appcenAttr) + appcenAttr;
        }
    }

    /**
     * 移除指定属性
     *
     * @param sourceAttr
     * @param removeAttr
     * @return
     */
    public static int remove(int sourceAttr, int removeAttr) {
        if (sourceAttr != 0) {
            if ((sourceAttr & removeAttr) == 0) {
                return sourceAttr; // 并不包含
            }
            return sourceAttr & ~removeAttr;
        }
        return sourceAttr;
    }

    /**
     * 字符串数组转数字
     *
     * @param attributes
     * @return
     */
    public static int convertInt(String... attributes) {
        if (attributes == null || attributes.length == 0) {
            return 0;
        }
        Map<String, String> map = dictDataApi.getDictDataList(TYPE, DictModuleEnum.CMS, getCurrentSite()).stream()
                .collect(Collectors.toMap(DictDataRespDTO::getLabel, DictDataRespDTO::getRemark));
        int v = 0;
        for (String attr : attributes) {
            String bit = map.get(attr);
            if (NumberUtil.isInteger(bit)) {
                v += Integer.parseInt(bit);
            }
        }
        return v;
    }

    /**
     * 转属性数组
     *
     * @param attributes
     * @return
     */
    public static String[] convertStr(Integer attributes) {
        if (attributes == null || attributes == 0) {
            return ArrayUtils.EMPTY_STRING_ARRAY;
        }
        Map<Integer, String> map = dictDataApi.getDictDataList(TYPE, DictModuleEnum.CMS, getCurrentSite()).stream()
                .collect(Collectors.toMap(d -> Integer.parseInt(d.getRemark()), DictDataRespDTO::getLabel));
        ArrayList<Integer> binaryList = NumberUtils.getBinaryList(attributes);
        return binaryList.stream().map(map::get).toArray(String[]::new);
    }

    /**
     * 获取指定内容属性对应的位码
     *
     * @param attr
     * @return
     */
    public static int bit(String attr) {
        Map<String, Integer> map = dictDataApi.getDictDataList(TYPE, DictModuleEnum.CMS, getCurrentSite()).stream()
                .collect(Collectors.toMap(DictDataRespDTO::getValue, d -> Integer.valueOf(d.getRemark())));
        return map.get(attr);
    }

    public static boolean hasAttribute(int attributes, String attrStr) {
        int bit = bit(attrStr);
        return (attributes & bit) == bit;
    }
}

