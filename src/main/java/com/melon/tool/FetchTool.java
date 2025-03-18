package com.melon.tool;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.melon.prompt.Langchain4jPrompt.MCP_RESULT;

/**
 * 网页内容获取工具
 * 使用uvx命令运行mcp-server-fetch
 */
@Component
@Slf4j
public class FetchTool {

    private final ChatLanguageModel chatLanguageModel;

    @Value("${mcp.fetch.timeout:120}")
    private int timeout;

    @Value("${mcp.fetch.debug:false}")
    private boolean debug;

    @Autowired
    public FetchTool(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
        log.info("FetchTool初始化完成，timeout={}秒，debug={}", timeout, debug);
    }

    /**
     * 获取网页内容并回答问题
     * @param question 用户问题
     * @return 回答
     */
    @Tool("获取网页内容并回答问题")
    public String fetchAndAnswer(String question) {
        log.info("收到获取网页内容请求: {}", question);

        try {
            // 创建MCP传输
            Map<String, String> env = new HashMap<>();
            env.put("PYTHONIOENCODING", "utf-8");

            // 使用更详细的命令配置
            McpTransport transport = new StdioMcpTransport.Builder()
                    .command(List.of("uvx", "mcp-server-fetch"))
                    .environment(env)
                    .logEvents(true)
                    .build();

            // 创建MCP客户端
            McpClient mcpClient = new DefaultMcpClient.Builder()
                    .transport(transport)
                    .build();

            // 创建工具提供者
            McpToolProvider toolProvider = McpToolProvider.builder()
                    .mcpClients(List.of(mcpClient))
                    .build();

            // 定义Bot接口
            FetchTool.FetchBot bot = AiServices.builder(FetchTool.FetchBot.class)
                    .chatLanguageModel(chatLanguageModel)
                    .toolProvider(toolProvider)
                    .build();
            try {
                // 调用Bot回答问题
                String response = bot.chat(question);
                log.info("获取到GitHub问题回答: {}", response);
                // 使用AI模型回答问题
                String answer = chatLanguageModel.chat(String.format(MCP_RESULT,response, question));

                log.info("AI回答: {}", answer);
                return answer;
            } catch (Exception e) {
                log.error("调用Bot回答问题时发生错误", e);
                return "向GitHub提问失败: " + e.getMessage() + "\n\n请确保您的问题与GitHub相关，并且GitHub令牌有足够的权限。";
            }
        } catch (Exception e) {
            log.error("获取网页内容时发生错误", e);
            return "抱歉，获取网页内容时发生错误: " + e.getMessage();
        }
    }

    /**
     * Fetch Bot接口
     */
    interface FetchBot {
        String chat(@UserMessage String message);
    }
} 