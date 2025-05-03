package cn.iocoder.yudao.module.cms.controller.app.customForm.vo;

import com.xingyuv.captcha.model.vo.CaptchaVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - 自定义表单新增 Request VO")
@Data
public class CmsCustomFormSubmitReqVO {

    @Schema(description = "验证码数据")
    private CaptchaVO captcha;

    @Schema(description = "表单数据 ")
    private Map<String, Object> formData;

}