# LangChain4j与Spring Boot集成示例

这个项目展示了如何将LangChain4j与Spring Boot集成，创建一个功能丰富的AI应用程序，包括多种工具的集成和自动工具选择功能。

## 功能特点

- **多种AI工具集成**：
  - DeepSeek集成：使用DeepSeek API进行高效对话
  - Tavily网络搜索：实时网络搜索功能，获取最新信息
  - Ollama集成：使用本地Ollama模型进行对话

- **智能工具选择**：
  - 自动分析用户问题，选择最合适的工具
  - 支持混合模式，结合多种工具的优势

- **用户友好界面**：
  - 简洁直观的Web界面
  - 示例问题快速上手
  - 响应式设计，适配各种设备

## 技术栈

- **后端**：
  - Spring Boot 3.x
  - LangChain4j
  - DeepSeek API集成
  - Tavily MCP集成
  - Ollama集成
  - MCP (Model Context Protocol) 工具

- **前端**：
  - Thymeleaf模板引擎
  - 现代CSS和JavaScript
  - 响应式设计

## 快速开始

### 前提条件

- JDK 17+
- Maven 3.6+
- Node.js和npm（用于MCP工具）
- DeepSeek API密钥（用于DeepSeek模型）
- Tavily API密钥（用于网络搜索）
- Ollama（可选，用于本地模型）

### 环境变量设置

在运行应用前，需要设置以下环境变量：

```bash
# Ollama配置（可选）
export OLLAMA_BASE_URL=http://localhost:11434
```

### DeepSeek配置

在 `src/main/resources/application.yml` 中配置DeepSeek API密钥：

```yaml
langchain4j:
  chat:
    enable: deepseek
    deepseek:
      api-key: your-deepseek-api-key
      model-name: deepseek-chat
      temperature: 0.0
      max-tokens: 4096
      base-url: https://api.deepseek.com
```

### Tavily网络搜索配置

在 `src/main/resources/application.yml` 中配置Tavily API密钥：

```yaml
mcp:
  tavily:
    api-key: your-tavily-api-key
```

### 安装MCP工具

```bash
# 安装uvx工具
npm install -g @modelcontextprotocol/uvx

# 安装Tavily MCP服务器
uvx install @modelcontextprotocol/server-tavily
```

### 构建和运行

```bash
# 克隆仓库
git clone https://github.com/melon1010/LangChain4j-Springboot.git
cd LangChain4j-Springboot

# 构建项目
mvn clean package

# 运行应用
java -jar target/langchain4j-springboot-0.0.1-SNAPSHOT.jar
```

应用将在 http://localhost:8080 启动。

## 使用指南

### 主页

访问 http://localhost:8080 进入主页，可以使用AI智能工具。

### AI智能工具

- 访问 http://localhost:8080/ai-tools
- 输入问题，系统将自动选择合适的工具
- 系统会显示使用了哪种工具来回答问题

**工具选择逻辑**：
- 如果问题涉及网络搜索、实时信息或新闻，系统会使用 **Tavily 网络搜索**
- 其他问题则使用 **DeepSeek 模型**直接回答

## 配置

主要配置文件位于 `src/main/resources/application.yml`。项目支持多种AI模型配置：

### DeepSeek配置（推荐）

```yaml
langchain4j:
  chat:
    enable: deepseek
    deepseek:
      api-key: your-deepseek-api-key
      model-name: deepseek-chat
      temperature: 0.0
      max-tokens: 4096
      base-url: https://api.deepseek.com
```

### Tavily网络搜索配置

```yaml
mcp:
  tavily:
    api-key: your-tavily-api-key
```

### Ollama配置

```yaml
langchain4j:
  chat:
    enable: ollama
    ollama:
      base-url: http://localhost:11434
      model-name: qwen2.5:7b
      temperature: 0.0
      timeout: 60s
```

## 故障排除

### DeepSeek问题

- 确保DeepSeek API密钥有效且账户有足够的额度
- 检查网络连接是否正常
- 验证base-url是否正确（https://api.deepseek.com）
- 查看日志中的详细错误信息

### Tavily网络搜索问题

- 确保Tavily API密钥有效且账户有足够的配额
- 检查网络连接是否正常
- 确保已安装Node.js和npm（用于MCP服务器）
- 安装Tavily MCP服务器：`npx -y @modelcontextprotocol/server-tavily`
- 查看日志中的详细错误信息

### Ollama问题

- 确保Ollama服务正在运行
- 检查配置的模型是否已在Ollama中安装
- 调整超时设置以适应较大的请求

## 贡献

欢迎贡献代码、报告问题或提出改进建议！请遵循以下步骤：

1. Fork仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 详情请参阅 [LICENSE](LICENSE) 文件。

## 致谢

- [LangChain4j](https://github.com/langchain4j/langchain4j) - Java的LangChain实现
- [Spring Boot](https://spring.io/projects/spring-boot) - 简化Spring应用开发的框架
- [DeepSeek](https://www.deepseek.com/) - 高效的AI模型API
- [Tavily](https://tavily.com/) - 实时网络搜索API
- [Ollama](https://ollama.ai/) - 本地运行大型语言模型的工具
- [Model Context Protocol](https://github.com/modelcontextprotocol) - 连接AI模型与外部工具的协议 
