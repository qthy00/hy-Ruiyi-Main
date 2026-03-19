package cn.iocoder.yudao.module.staticize.tag.impl;


import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateHashModel;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateSequenceModel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;


/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：列表分组
 * @date 2025/4/12 03:56
 **/
@Component
@RequiredArgsConstructor
public class GroupByFunction extends AbstractFunc {

	static final String FUNC_NAME = "groupBy";

	private static final String DESC = "将列表数据按列表项指定字段分组";

	private static final String ARG1_NAME = "列表数据";

	private static final String ARG2_NAME = "列表项字段名";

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
		if (StrUtils.isEmpty(args)) {
			return StringUtils.EMPTY;
		}
		String groupBy = args[1].toString();
		if (args[0] instanceof TemplateSequenceModel dataList) {
			return groupBy(dataList, groupBy);
		}
		return Map.of();
	}

	public static Map<String, List<TemplateModel>> groupBy(TemplateSequenceModel list, String groupBy) throws TemplateModelException {
		Map<String, List<TemplateModel>> map = new HashMap<>();
		for (int i = 0; i < list.size(); i++) {
			TemplateModel itemModel = list.get(i);
			if (itemModel instanceof TemplateHashModel model) {
				String key = model.get(groupBy).toString();
				List<TemplateModel> groupList = map.get(key);
				if (Objects.isNull(groupList)) {
					groupList = new ArrayList<>();
					map.put(key, groupList);
				}
				groupList.add(itemModel);
			}
		}
		return map;
	}

	@Override
	public List<FuncArg> getFuncArgs() {
		return List.of(
				new FuncArg(ARG1_NAME, FuncArgType.Array, true),
				new FuncArg(ARG2_NAME, FuncArgType.String, true)
		);
	}
}
