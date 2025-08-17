package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getCurrentSite;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：获取字典指定值数据
 * @date 2025/3/18 02:59
 **/
@Component
@RequiredArgsConstructor
public class DictFunction extends AbstractFunc {

    private static final String FUNC_NAME = "dict";

    private static final String DESC = "获取字典数据列表，例如：`${dict('YesOrNo', 'true')}`";

    private static final String ARG1_NAME = "字典类型";

    private static final String ARG2_NAME = "字典数据值";

    //private static final String ARG3_NAME = "国际化标识";

    private final DictDataApi dictDataApi;


    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws TemplateModelException {
        if (args.length < 1) {
            return List.of();
        }
        String dictType = args[0].toString();
        if (StringUtils.isBlank(dictType)) {
            return List.of();
        }
        String dictValue = (args.length > 1 && Objects.nonNull(args[1])) ? args[1].toString() : StringUtils.EMPTY;
        List<DictDataRespDTO> datas = dictDataApi.getDictDataList(dictType, DictModuleEnum.CMS, getCurrentSite());

        if (StringUtils.isNotBlank(dictValue)) {
            Optional<DictDataRespDTO> first = datas.stream().filter(data -> StringUtils.equals(data.getValue(), dictValue)).findFirst();
            if (first.isEmpty()) {
                return List.of();
            }
            return List.of(first.get());
        }
        return datas;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true, null),
                new FuncArg(ARG2_NAME, FuncArgType.String, false, null)
                //new FuncArg(ARG3_NAME, FuncArgType.String, false, null)
        );
    }
}

