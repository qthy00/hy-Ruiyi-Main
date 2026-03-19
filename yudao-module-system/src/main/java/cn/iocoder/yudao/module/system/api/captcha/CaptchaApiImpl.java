package cn.iocoder.yudao.module.system.api.captcha;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/4 03:14
 **/
@Service
@RequiredArgsConstructor
public class CaptchaApiImpl implements CaptchaApi {

    private final CaptchaService captchaService;


    @Override
    public ResponseModel getCaptcha(CaptchaVO data) {
        return captchaService.get(data);
    }


    @Override
    public ResponseModel checkCaptcha(CaptchaVO data) {
        return captchaService.check(data);
    }

}
