package cn.iocoder.yudao.module.cms.member.service.dynamicPage;

import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberRegisterTemplate;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 08:57
 **/
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + AccountRegisterDynamicPageType.TYPE)
public class AccountRegisterDynamicPageType implements CmsDynamicPageTypeService {

    public static final String TYPE = "AccountRegister";

    public static final String REQUEST_PATH = "account/register";

    public static final List<RequestArg> REQUEST_ARGS =  List.of(
            REQUEST_ARG_SITE_ID,
            REQUEST_ARG_PUBLISH_PIPE_CODE,
            REQUEST_ARG_PREVIEW
    );

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "会员注册页";
    }

    @Override
    public String getRequestPath() {
        return REQUEST_PATH;
    }

    @Override
    public List<RequestArg> getRequestArgs() {
        return REQUEST_ARGS;
    }

    @Override
    public String getPublishPipeKey() {
        return PublishPipeProp_MemberRegisterTemplate.KEY;
    }
}

