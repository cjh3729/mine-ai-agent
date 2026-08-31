package com.cjh.mine_image_search_mcp_server;

import com.cjh.mine_image_search_mcp_server.tools.ImageSearchTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MineImageSearchMcpServerApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(MineImageSearchMcpServerApplication.class);
		app.setLogStartupInfo(false); // 代码层面再次确保不打印启动信息
		app.run(args);
	}


	@Bean
	public ToolCallbackProvider toolCallbackProvider(ImageSearchTool imageSearchTool){
		return MethodToolCallbackProvider.builder()
				.toolObjects(imageSearchTool)
				.build();
	}
}
