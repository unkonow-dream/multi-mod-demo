package com.sakura.democore.exception;


import com.sakura.democore.common.R;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice(basePackages = "com.sakura.demo.controller")
public class GlobalExceptionHandler {
    public R handleException(Exception e) {
        e.printStackTrace();
        return R.error().message("服务器异常");
    }
}
