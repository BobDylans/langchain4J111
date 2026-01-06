package com.melon.tool;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static com.melon.prompt.Langchain4jPrompt.MCP_RESULT;

/**
 * Tavily网络查询工具
 * 直接使用Tavily REST API进行搜索
 */
@Slf4j
@Component
public class TavilyTool {

    private final ChatLanguageModel chatLanguageModel;
    private final RestTemplate restTemplate;
    
    @Value("${mcp.tavily.api-key:}")
    private String tavilyApiKey;
    
    private static final String TAVILY_API_URL = "https://api.tavily.com/search";

    @Autowired
    public TavilyTool(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * 使用Tavily进行网络搜索
     *
     * @param question 用户的问题
     * @return 搜索结果回答
     */
    @Tool("使用Tavily进行网络搜索")
    public String searchWithTavily(String question) {
        log.info("使用Tavily搜索问题: {}", question);
        
        if (tavilyApiKey == null || tavilyApiKey.isEmpty()) {
            String errorMsg = "Tavily API密钥未配置。请在 application.yml 中配置 mcp.tavily.api-key";
            log.warn(errorMsg);
            return errorMsg;
        }
        
        try {
            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("api_key", tavilyApiKey);
            requestBody.put("query", question);
            requestBody.put("include_answer", true);
            requestBody.put("max_results", 5);
            
            log.info("向Tavily API发送搜索请求: {}", question);
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 创建 HttpEntity
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            
            // 调用Tavily API
            String response = restTemplate.postForObject(
                TAVILY_API_URL,
                entity,
                String.class
            );
            
            log.info("获取到Tavily搜索结果");
            
            // 解析响应
            JSONObject result = JSON.parseObject(response);
            
            // 提取搜索结果
            StringBuilder searchResults = new StringBuilder();
            if (result.containsKey("answer")) {
                searchResults.append("总结: ").append(result.getString("answer")).append("\n\n");
            }
            
            if (result.containsKey("results")) {
                JSONArray results = result.getJSONArray("results");
                searchResults.append("详细结果:\n");
                for (int i = 0; i < results.size(); i++) {
                    JSONObject item = results.getJSONObject(i);
                    searchResults.append(i + 1).append(". ")
                        .append(item.getString("title")).append("\n")
                        .append("链接: ").append(item.getString("url")).append("\n")
                        .append("内容: ").append(item.getString("content")).append("\n\n");
                }
            }
            
            String finalResult = searchResults.toString();
            log.info("Tavily搜索完成，结果长度: {}", finalResult.length());
            return finalResult;
            
        } catch (Exception e) {
            log.error("Tavily搜索失败", e);
            return "Tavily搜索失败: " + e.getMessage() + "\n\n可能的原因：\n1. Tavily API密钥无效\n2. 网络连接问题\n3. Tavily服务暂时不可用";
        }
    }
}
