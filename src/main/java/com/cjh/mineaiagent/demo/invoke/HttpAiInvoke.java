package com.cjh.mineaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import cn.hutool.json.JSONUtil;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * http调用ai
 */
public class HttpAiInvoke {

    public static void main(String[] args) {
        // 1. 配置你的 Workspace ID 和 API Key
        String workspaceId = TestApiKey.WORKSPACE_ID;
        String apiKey = TestApiKey.API_KEY;

        // 2. 构建专属业务空间的 API 地址
        String url = String.format("https://%s.cn-beijing.maas.aliyuncs.com/api/v1/services/aigc/text-generation/generation", workspaceId);

        // 3. 构建请求体 (Body)
        // 使用 Map 来构建 JSON 结构，清晰明了
        Map<String, Object> inputMap = new HashMap<>();
        inputMap.put("messages", Arrays.asList(
                Map.of("role", "system", "content", "You are a helpful assistant."),
                Map.of("role", "user", "content", "你是谁？")
        ));

        Map<String, Object> parametersMap = new HashMap<>();
        parametersMap.put("result_format", "message");

        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("model", "qwen-plus");
        bodyMap.put("input", inputMap);
        bodyMap.put("parameters", parametersMap);

        // 将 Map 转换为 JSON 字符串
        String jsonBody = JSONUtil.toJsonStr(bodyMap);

        // 4. 使用 Hutool 发送 POST 请求
        HttpResponse response = HttpRequest.of(url)
                .method(Method.POST)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .execute();

        // 5. 处理响应
        if (response.isOk()) {
            System.out.println("请求成功，响应内容：");
            System.out.println(response.body());
        } else {
            System.err.println("请求失败！");
            System.err.println("状态码: " + response.getStatus());
            System.err.println("响应体: " + response.body());
        }
    }
}