package cn.iocoder.yudao.module.staticize.tag.impl;

import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：提取URL域名
 * @date 2025/4/12 03:55
 **/
@Component
@RequiredArgsConstructor
public class GetDomainFunction extends AbstractFunc {

	static final String FUNC_NAME = "getDomain";

	private static final String DESC = "提取URL的域名";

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
			return StringUtils.EMPTY;
		}
		String str = args[0].toString();
		if (StringUtils.isBlank(str)) {
			return StringUtils.EMPTY;
		}
		return StringUtils.substringBefore(StringUtils.substringAfter(str, "://"), "/");
	}

	@Override
	public List<FuncArg> getFuncArgs() {
		return List.of(new FuncArg("URL", FuncArgType.String, true, null));
	}
}
