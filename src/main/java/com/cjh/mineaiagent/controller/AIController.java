package com.cjh.mineaiagent.controller;

import com.cjh.mineaiagent.agent.MineManus;
import com.cjh.mineaiagent.app.LoveApp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.awt.event.TextEvent;
import java.io.IOException;

@RestController
@RequestMapping("/ai")
@Tag(name = "AI接口层")
public class AIController {
    @Resource
    LoveApp loveApp;
    @Resource
    ChatModel dashscopeChatModel;
    @Resource
    ToolCallback[] allTools;

    @Operation(summary = "同步调用恋爱大师应用")
    @GetMapping("/love_app/chat/sync")
    public  String doWithLovaAppSync(String message,String chatId){
       return loveApp.doChat(message,chatId);
    }

    @Operation(summary = "SSE流式调用恋爱大师接口")
    @GetMapping(value = "/love_app/chat/sse",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppSSE(String message,String chatId){
        return loveApp.doChatByStream(message,chatId);
    }
    @Operation(summary = "server_sent_event方式流式调用接口")
    @GetMapping(value = "love_app/app/chat/server_sent_event")
    public  Flux<ServerSentEvent<String>> doChatWithLoveAppServerSentEvent(String message,String chatId){
        return  loveApp.doChatByStream(message,chatId)
                .map(chuck-> ServerSentEvent.<String>builder().data(chuck).build());
    }

    @Operation(summary = "SseEmitter方式订阅输出流来调用接口")
    @GetMapping(value = "love_app/app/chat/sse_emitter")
    public SseEmitter doChatWithLoveAppServerSseEmitter(String message, String chatId){
        //三分钟超时
        SseEmitter sseEmitter=new SseEmitter(180000L);
        //获取Flux相应输出流并且通过订阅推送给 SseEmitter
        loveApp.doChatByStream(message,chatId).subscribe(chuck->{
                    try {
                        sseEmitter.send(chuck);
                    } catch (IOException e) {
                        sseEmitter.completeWithError(e);
                    }


                }
        ,sseEmitter::completeWithError,sseEmitter::complete);

        return sseEmitter;
    }
    @Operation(summary = "访问manus智能体")
    @GetMapping("/manus/chat")
    public  SseEmitter doChatWithMenus(String message){
        MineManus mineManus=new MineManus(allTools,dashscopeChatModel);

       return mineManus.runStream(message);
    }

}
