package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/22 04:48
 **/
@Data
public class MemberSecurityInfo {

    private String password;


    private String mobile;


    private String email;

    private String name;

    private Boolean deviceManagement;

    private Boolean securityNotify;

    private String riskBehavior;

    public boolean hasPassword(){
        return StringUtils.isNotEmpty(password);
    }

    public boolean isMobileBound(){
        return StringUtils.isNotEmpty(mobile);
    }


    public boolean isEmailBound(){
        return StringUtils.isNotEmpty(email);
    }

    public boolean isRealNameVerified(){
        return StringUtils.isNotEmpty(name);
    }


    public boolean isTwoFactorEnabled(){
        return true;
    }


    public boolean hasNoRecentRiskBehavior(){
        return true;
    }

}
