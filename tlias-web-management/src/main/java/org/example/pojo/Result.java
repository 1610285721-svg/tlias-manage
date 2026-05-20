package org.example.pojo;

import lombok.Data;

/**
 * 全局统一返回结果类
 * 用于接口统一响应格式：code(状态)、msg(信息)、data(数据)
 */
@Data
public class Result {

    private Integer code;    // 编码：1成功，0为失败
    private String msg;     // 错误信息
    private Object data;    // 返回数据

    /**
     * 成功响应（无返回数据）
     * @return 统一结果对象
     */
    public static Result success() {
        Result result = new Result();
        result.code = 1;
        result.msg = "success";
        return result;
    }

    /**
     * 成功响应（携带返回数据）
     * @param object 要返回的数据
     * @return 统一结果对象
     */
    public static Result success(Object object) {
        Result result = new Result();
        result.data = object;
        result.code = 1;
        result.msg = "success";
        return result;
    }

    /**
     * 失败响应（自定义错误信息）
     * @param msg 错误信息
     * @return 统一结果对象
     */
    public static Result error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 0;
        return result;
    }
}