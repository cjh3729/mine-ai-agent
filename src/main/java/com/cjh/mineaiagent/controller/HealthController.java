package com.cjh.mineaiagent.controller;

import com.sun.source.doctree.SummaryTree;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Controller
@RequestMapping("/health")
@Tag(name = "健康测试")
public class HealthController {

        @Operation(summary = "健康检查接口")
        @GetMapping("/check")
        public  void healthCheck(){

        }
}
