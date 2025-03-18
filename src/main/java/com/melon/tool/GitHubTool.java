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
 * GitHub工具类，用于与GitHub交互
 */
@Slf4j
@Component
public class GitHubTool {

    private final ChatLanguageModel chatLanguageModel;
    
    @Value("${mcp.github.token}")
    private String githubToken;

    @Autowired
    public GitHubTool(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }
    
    /**
     * 向GitHub提出任意问题
     *
     * @param question 用户的问题
     * @return 回答
     */
    @Tool("向GitHub提出任意问题")
    public String askGitHubQuestion(String question) {
        log.info("向GitHub提出问题: {}", question);
        
        try {
            
            // 创建MCP传输
            Map<String, String> env = new HashMap<>();
            env.put("GITHUB_PERSONAL_ACCESS_TOKEN", githubToken);
            
            log.info("正在创建MCP传输，使用npx运行@modelcontextprotocol/server-github");
            
            // 使用更详细的命令配置
            McpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of("npx", "-y", "@modelcontextprotocol/server-github@latest"))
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
            GitHubBot bot = AiServices.builder(GitHubBot.class)
                .chatLanguageModel(chatLanguageModel)
                .toolProvider(toolProvider)
                .build();
            try {
                // 调用Bot回答问题
                String response = bot.chat(question);
                log.info("获取到GitHub问题回答: {}", response);
                return response;
            } catch (Exception e) {
                log.error("调用Bot回答问题时发生错误", e);
                return "向GitHub提问失败: " + e.getMessage() + "\n\n请确保您的问题与GitHub相关，并且GitHub令牌有足够的权限。";
            } finally {
                log.info("关闭MCP客户端");
                mcpClient.close();
            }
        } catch (Exception e) {
            log.error("向GitHub提问失败", e);
            return "向GitHub提问失败: " + e.getMessage() + "\n\n可能的原因：\n1. Node.js或npm未正确安装\n2. GitHub令牌无效或权限不足\n3. 网络连接问题\n4. @modelcontextprotocol/server-github包安装失败";
        }
    }

    /**
     * 向GitHub提出任意问题（别名方法，与askGitHubQuestion功能相同）
     *
     * @param question 用户的问题
     * @return 回答
     */
    public String askGitHub(String question) {
        return askGitHubQuestion(question);
    }

    /**
     * GitHub Bot接口
     */
    interface GitHubBot {
        String chat(@UserMessage String message);
    }
} 