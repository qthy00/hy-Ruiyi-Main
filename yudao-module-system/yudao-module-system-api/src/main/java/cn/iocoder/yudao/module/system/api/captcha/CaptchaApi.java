package cn.iocoder.yudao.module.system.api.captcha;

import com.xingyuv.captcha.model.common.ResponseModel;
import com.xingyuv.captcha.model.vo.CaptchaVO;

/**
 * @author Lilia
 * @Description 验证码接口
 * @date 2025/5/4 03:12
 **/
public interface CaptchaApi {


    ResponseModel getCaptcha(CaptchaVO data);

    ResponseModel checkCaptcha(CaptchaVO data);
}
