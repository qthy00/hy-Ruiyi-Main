package cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 13:02
 **/
@Data
public class CmsPublishPipePropVO {
    private String pipeCode;

    private String pipeName;

    private Map<String, Object> props;

    public static CmsPublishPipePropVO newInstance(String pipeCode, String pipeName, Map<String, Object> props) {
        CmsPublishPipePropVO ppp = new CmsPublishPipePropVO();
        ppp.setPipeCode(pipeCode);
        ppp.setPipeName(pipeName);
        ppp.setProps(Objects.requireNonNullElse(props, new HashMap<>()));
        return ppp;
    }

}
