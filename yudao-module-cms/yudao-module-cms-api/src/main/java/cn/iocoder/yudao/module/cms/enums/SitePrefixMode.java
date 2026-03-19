package cn.iocoder.yudao.module.cms.enums;


/**
 * @author Lilia
 * @Description 站点路径模式，决定模板上下文${Prefix}取值
 * @date 2025/4/12 03:00
 **/
public class SitePrefixMode {

	/**
	 * 相对路径，Prefix = "/"
	 */
	public static final String Relative = "relative";

	/**
	 * 绝对路径， Prefix = "SiteUrl"
	 */
	public static final String Absolute = "absolute";

	public static boolean isRelative(String v) {
		return Relative.equals(v);
	}
	
	public static boolean isAbsolute(String v) {
		return Absolute.equals(v);
	}
}
