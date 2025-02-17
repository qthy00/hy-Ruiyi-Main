package cn.iocoder.yudao.framework.common.exception;

import cn.iocoder.yudao.framework.common.exception.enums.ServiceErrorCodeRange;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 20:27
 **/
@Data
@EqualsAndHashCode(callSuper = true)
public class ImageException extends RuntimeException{

    /**
     * 业务错误码
     *
     * @see ServiceErrorCodeRange
     */
    @Getter
    private Integer code;
    /**
     * 错误提示
     */
    private String message;

    /**
     * 空构造方法，避免反序列化问题
     */
    public ImageException() {
    }

    public ImageException(String message) {
        super(message);
    }


    public ImageException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ImageException setCode(Integer code) {
        this.code = code;
        return this;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public ImageException setMessage(String message) {
        this.message = message;
        return this;
    }
}
