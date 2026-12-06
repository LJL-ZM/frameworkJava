package com.bea.beacommondomain.constants;

/**
 * 通用常量
 *
 * @author bea
 */
public class CommonConstants {

    /**
     * 通用日期格式
     */
    public static final String STANDARD_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 默认编码
     */
    public static final String UTF8 = "UTF-8";

    /**
     * 默认分隔符
     */
    public static final String DEFAULT_DELIMITER = ", ";

    /**
     * 空字符串
     */
    public static final String EMPTY_STR = "";

    /**
     * HTTP 状态码在统一状态码中的前缀长度
     * 统一状态码为 6 位数字，前 3 位是 HTTP 状态码，后 3 位是业务细分码
     */
    public static final int HTTP_CODE_PREFIX_LENGTH = 3;

    /**
     * 私有构造，禁止实例化
     */
    private CommonConstants() {
    }
}
