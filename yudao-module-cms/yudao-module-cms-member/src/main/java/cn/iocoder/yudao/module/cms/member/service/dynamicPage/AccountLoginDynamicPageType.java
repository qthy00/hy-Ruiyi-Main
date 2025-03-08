package cn.iocoder.yudao.module.cms.member.service.dynamicPage;


import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberLoginTemplate;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:41
 **/
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + AccountLoginDynamicPageType.TYPE)
public class AccountLoginDynamicPageType implements CmsDynamicPageTypeService {
    public static final String TYPE = "AccountLogin";

    public static final String REQUEST_PATH = "account/login";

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
        return "会员登录页";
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
        return PublishPipeProp_MemberLoginTemplate.KEY;
    }
}

