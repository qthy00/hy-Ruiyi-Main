package cn.iocoder.yudao.module.cms.framework.excel;

import cn.iocoder.yudao.framework.excel.core.function.ExcelColumnSelectFunction;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/11 00:21
 **/
@Service
public class ModelExcelColumnSelectFunction implements ExcelColumnSelectFunction {
    public static final String NAME = "getCmsCategoryNameList"; // 防止和别的模块重名

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public List<String> getOptions() {
        ModelUtils.getInstance();
        return ModelUtils.getModelNames();
    }
}
