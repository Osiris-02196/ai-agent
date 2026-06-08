package com.oxiris.yuaiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 联网搜索
 */
public class WebSearchTool {

    // SearchAPI 的搜索接口地址
    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    private final String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    @Tool(description = "Search for information from Baidu Search Engine")
    public String searchWeb(
            @ToolParam(description = "Search query keyword") String query) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("q", query);
        paramMap.put("api_key", apiKey);
        paramMap.put("engine", "baidu");
        try {
            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
            // 取出返回结果的前 5 条
            JSONObject jsonObject = JSONUtil.parseObj(response);
            // 提取 organic_results 部分
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            List<Object> objects = organicResults.subList(0, 5);
            // 拼接搜索结果为字符串
            StringBuilder sb = new StringBuilder("搜索结果（共" + objects.size() + "条）：");
            for (int i = 0; i < objects.size(); i++) {
                JSONObject item = (JSONObject) objects.get(i);
                String title = item.getStr("title", "");
                String snippet = item.getStr("snippet", "");
                String link = item.getStr("link", "");
                String source = item.getStr("displayed_link", "");
                String date = item.getStr("date", "");
                sb.append(" [").append(i + 1).append("] ").append(title);
                if (!source.isBlank()) {
                    sb.append(" (").append(source);
                    if (!date.isBlank()) {
                        sb.append(", ").append(date);
                    }
                    sb.append(")");
                }
                if (!snippet.isBlank()) {
                    sb.append(" - ").append(snippet);
                }
                sb.append(" | ");
            }
            return sb.toString();
        } catch (Exception e) {
            return "Error searching Baidu: " + e.getMessage();
        }
    }
}
