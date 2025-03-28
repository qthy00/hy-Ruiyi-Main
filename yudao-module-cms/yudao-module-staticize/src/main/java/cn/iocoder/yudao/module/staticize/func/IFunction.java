package cn.iocoder.yudao.module.staticize.func;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:31
 **/
public interface IFunction {
    /**
     * 函数使用名<br/>
     * 例如：${replace(txt, 'findStr', 'repStr')}
     *
     * @return
     */
    String getFuncName();

    /**
     * 描述
     *
     * @return
     */
    String getDesc();

    /**
     * 获取函数参数定义列表
     *
     * @return
     */
    default List<FuncArg> getFuncArgs() {
        return List.of();
    }

    /**
     * 函数别名
     */
    default List<String> getAliases() {
        return List.of();
    }

    /**
     * 模板函数参数
     */
    @Getter
    @Setter
    class FuncArg {

        private String name;

        private FuncArgType type;

        private boolean required;

        private String desc;

        private String defaultValue;

        public FuncArg(String name, FuncArgType type, boolean required) {
            this(name, type, required, "", "");
        }

        public FuncArg(String name, FuncArgType type, boolean required, String desc) {
            this(name, type, required, desc, "");
        }

        public FuncArg(String name, FuncArgType type, boolean required, String desc, String defaultValue) {
            this.name = name;
            this.type = type;
            this.required = required;
            this.desc = desc;
            this.defaultValue = defaultValue;
        }
    }

    enum FuncArgType {
        String, Int, Long, Float, Double, DateTime, Boolean, Array
    }
}
