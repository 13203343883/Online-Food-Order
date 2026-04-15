package com.foodorder.util;

import lombok.Data;

/**
 * 统一返回结果
 * @param <T> 数据类型
 */
@Data
public class Result<T> {
    // 响应码：200成功，500失败，400参数错误
    private Integer code;
    // 提示信息
    private String msg;
    // 响应数据
    private T data;

    private Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    // 成功（无数据）
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    // 成功（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // 失败
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }

    // 参数错误
    public static <T> Result<T> badRequest(String msg) {
        return new Result<>(400, msg, null);
    }
}