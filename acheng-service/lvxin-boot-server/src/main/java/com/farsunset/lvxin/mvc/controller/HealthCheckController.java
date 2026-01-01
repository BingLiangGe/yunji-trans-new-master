package com.farsunset.lvxin.mvc.controller;

import com.farsunset.lvxin.model.dto.BaseResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class HealthCheckController {

    @GetMapping(value = "/health/check")
    public BaseResult check() {
        return BaseResult.make();
    }
}
