package cn.iocoder.yudao.module.cms.controller.app.customForm;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.app.customForm.vo.CmsCustomFormSubmitReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.dal.redis.CustomFormCaptchaDAO;
import cn.iocoder.yudao.module.cms.enums.CustomFormConsts;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormMetaModelType;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormService;
import cn.iocoder.yudao.module.cms.service.customForm.ICustomFormApiService;
import cn.iocoder.yudao.module.system.api.captcha.CaptchaApi;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.xingyuv.captcha.model.common.ResponseModel;
import com.xingyuv.captcha.model.vo.CaptchaVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INVALID_REQUEST_ARG;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.AUTH_MISSING_UUID;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.AUTH_NOT_LOGIN;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/3 09:53
 **/
@Tag(name = "用户 APP - 自定义表单")
@RestController
@RequestMapping("/cms/custom-form")
@Validated
@RequiredArgsConstructor
public class AppCmsCustomFormController {

    private final CmsCustomFormService customFormService;

    private final ICustomFormApiService customFormApiService;

    private final CustomFormCaptchaDAO captchaCache;

    private final CaptchaApi captchaApi;

    @PostMapping("/captchaImage")
    @Operation(summary = "获得验证码")
    @Parameter(name = "formId", description = "表单编号", required = true)
    @PermitAll
    public ResponseModel getCaptchaImage(@RequestParam Long formId,
                                         @RequestBody CaptchaVO data,
                                         HttpServletRequest request) {
        assert request.getRemoteHost() != null;
        CmsCustomFormDO form = this.customFormService.getCustomForm(formId);
        // 是否需要验证码
        if (!YesOrNo.isYes(form.getNeedCaptcha())) {
            return ResponseModel.success();
        }
        // 是否登录
        Long userId = getLoginUserId();
        if (YesOrNo.isYes(form.getNeedLogin()) && !IdUtils.validate(userId)) {
            throw exception(AUTH_NOT_LOGIN);
        }
        String uuid = CustomFormConsts.tryToGetUUID(request);
        if (StringUtils.isEmpty(uuid)){
            throw exception(AUTH_MISSING_UUID);
        }
        data.setBrowserInfo(getRemoteId(request));
        return captchaApi.getCaptcha(data);
    }


    @PostMapping("/submit")
    @Operation(summary = "提交表单")
    @PermitAll
    public ResponseModel check(@RequestBody CmsCustomFormSubmitReqVO data, HttpServletRequest request) throws IOException {

        Map<String, Object> formData = data.getFormData();
        Long formId = MapUtils.getLong(formData, "formId");
        if (!IdUtils.validate(formId)) {
            throw exception(INVALID_REQUEST_ARG, formId);
        }

        CmsCustomFormDO form = this.customFormService.getCustomForm(formId);
        // 判断登录
        Long userId = getLoginUserId();
        if (YesOrNo.isYes(form.getNeedLogin()) && !IdUtils.validate(userId)) {
            throw exception(AUTH_NOT_LOGIN);
        }
        // 获取用户标识
        String uuid = CustomFormConsts.tryToGetUUID(request);
        if (StringUtils.isEmpty(uuid)){
            throw exception(AUTH_MISSING_UUID);
        }
        // 验证码
        if (YesOrNo.isYes(form.getNeedCaptcha())) {
            CaptchaVO captchaVO = data.getCaptcha();
            captchaVO.setBrowserInfo(getRemoteId(request));
            ResponseModel captcha = captchaApi.checkCaptcha(captchaVO);
        }

        String clientIp = ServletUtils.getClientIP(request);
        formData.put(CmsCustomFormMetaModelType.FIELD_DATA_ID.getCode(), IdUtils.getSnowflakeId());
        formData.put(CmsCustomFormMetaModelType.FIELD_MODEL_ID.getCode(), form.getId());
        formData.put(CmsCustomFormMetaModelType.FIELD_SITE_ID.getCode(), form.getSiteId());
        formData.put(CmsCustomFormMetaModelType.FIELD_CLIENT_IP.getCode(), clientIp);
        formData.put(CmsCustomFormMetaModelType.FIELD_UUID.getCode(), uuid);
        formData.put(CmsCustomFormMetaModelType.FIELD_CREATE_TIME.getCode(), LocalDateTime.now());
        if (YesOrNo.isYes(form.getNeedLogin())) {
            formData.put(CmsCustomFormMetaModelType.FIELD_UID.getCode(), userId);
        }
        customFormApiService.submit(form, formData);
        return ResponseModel.success();
    }








    public static String getRemoteId(HttpServletRequest request) {
        String ip = ServletUtils.getClientIP(request);
        String ua = request.getHeader("user-agent");
        if (StrUtil.isNotBlank(ip)) {
            return ip + ua;
        }
        return request.getRemoteAddr() + ua;
    }
}
