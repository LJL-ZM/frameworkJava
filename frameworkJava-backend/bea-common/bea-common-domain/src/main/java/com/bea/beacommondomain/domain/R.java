package com.bea.beacommondomain.domain;


import lombok.Data;

@Data
public class R<T> {
    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public R(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /*
     * 统一状态码
     */
    private int code;

    /*
     * 状态码对应的消息
     */
    private String msg;

    /*
     * 前端使用的数据
     */
    private T data;

    /**
     * 响应成功，不带返回数据
     * @param <T> 响应数据泛型
     * @return 成功响应对象
     */
    public static <T> R<T> ok() {
        return new R<T>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg());
    }


    /**
     * 响应成功，携带返回数据，使用默认成功提示信息
     * @param data 响应数据
     * @param <T> 响应数据泛型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data) {
        return new R<T>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /**
     * 响应成功，自定义提示信息并携带返回数据
     * @param msg 自定义成功提示消息
     * @param data 响应数据
     * @param <T> 响应数据泛型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(String msg, T data) {
        return new R<T>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /**
     * 响应失败，使用默认错误码和默认错误提示
     * @param <T> 响应数据泛型
     * @return 失败响应对象
     */
    public static <T> R<T> fail() {
        return new R<T>(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMsg());
    }

    /**
     * 响应失败，使用默认错误码，自定义错误提示信息
     * @param msg 自定义错误提示消息
     * @param <T> 响应数据泛型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(String msg) {
        return new R<T>(ResultCode.ERROR.getCode(), msg);
    }

    /**
     * 响应失败，自定义错误码与错误提示信息
     * @param code 自定义错误编码
     * @param msg 自定义错误提示消息
     * @param <T> 响应数据泛型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(int code, String msg) {
        return new R<T>(code, msg);
    }

    /**
     * 响应失败，自定义错误码、错误提示，同时携带附加数据
     * @param code 自定义错误编码
     * @param msg 自定义错误提示消息
     * @param data 附加返回数据
     * @param <T> 响应数据泛型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(int code, String msg, T data) {
        return new R<T>(code, msg, data);
    }


}

