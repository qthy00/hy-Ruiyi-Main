package cn.iocoder.yudao.module.cms.member.service.dynamicPage;

import cn.iocoder.yudao.module.cms.member.service.publishPipe.PublishPipeProp_MemberForgetPasswordTemplate;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 会员找回密码页
 * @date 2025/3/8 08:51
 **/
@Component(CmsDynamicPageTypeService.BEAN_PREFIX + AccountForgetPasswordDynamicPageType.TYPE)
public class AccountForgetPasswordDynamicPageType implements CmsDynamicPageTypeService {

    public static final String TYPE = "AccountForgetPassword";

    public static final String REQUEST_PATH = "account/forget_password";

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
        return "会员找回密码页";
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
        return PublishPipeProp_MemberForgetPasswordTemplate.KEY;
    }
}
