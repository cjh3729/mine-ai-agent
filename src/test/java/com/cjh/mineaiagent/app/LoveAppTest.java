package com.cjh.mineaiagent.app;

import cn.hutool.core.lang.UUID;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class LoveAppTest {
    @Resource
    LoveApp loveApp;

    @Test
    void doChat() {
        String chatId = UUID.randomUUID().toString();
        String msg = "你好呀，我叫小明,怎么找好看的女朋友呀";
        //第一轮
        System.out.println("第1轮");
        loveApp.doChat(msg, chatId);
        //第二轮
        System.out.println("第2轮");
        msg = "唉对了，你记得我的名字吗，我想看看你有没有记忆能力,还有这是第二次对话测试";
        loveApp.doChat(msg, chatId);
        //第三轮
        System.out.println("第3轮");
        msg = "请问这次对话是第几次对话测试呢";
        loveApp.doChat(msg, chatId);
    }

    @Test
    void testDoChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        loveApp.doChatWithReport("你好，我是小明,我想请问怎么能更好的跟另一半相处,我想让她更爱我，但我不知道怎么做", chatId);

    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        loveApp.doChatWithRag("你好，我是小明，我和老婆婚后关系不怎么好，我该怎么办",chatId);
    }

    @Test
    void doChatWithTools() {
        // 测试联网搜索问题的答案
//        testMessage("周末想带女朋友去上海约会，推荐几个适合情侣的小众打卡地？");

        // 测试网页抓取：恋爱案例分析
//        testMessage("最近和对象吵架了，看看编程导航网站（codefather.cn）的其他情侣是怎么解决矛盾的？");

        // 测试资源下载：图片下载
//        testMessage("直接下载一张适合做手机壁纸的星空情侣图片为文件");

        // 测试终端操作：执行代码
//        testMessage("执行 Python3 脚本来生成数据分析报告");

        // 测试文件操作：保存用户档案
        testMessage("我想请问下怎么找女朋友，同时保存我的恋爱档案为文件");

        // 测试 PDF 生成
//        testMessage("生成一份‘七夕约会计划’的PDF，包含餐厅预订、活动流程和礼物清单");
    }

    private void testMessage(String message) {
        String chatId = UUID.randomUUID().toString();
        String answer = loveApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithMcp() {

        String chatId = UUID.randomUUID().toString();
        //测试高德地图mcp
//        String message="帮我用查看下福建福州仓山区附近五公里有什么好的约会地点,最好可以带当地图片信息";
        String message="帮我搜索一些可爱的小动物的图片,如果是给链接的话别完了发给我";
        String answer = loveApp.doChatWithMcp(message, chatId);
        System.out.println(answer);
    }
}