package com.oxiris.yuaiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

public class WebScrapingTool {

    @Tool(description = "Scrape the content of a web page")
    public String scrapeWebPage(@ToolParam(description = "URL of the web page to scrape") String url) {
        try {
            Document doc = Jsoup.connect(url).get();
            // 返回纯文本而非 HTML，否则模型会被大量标签干扰
            return doc.body().text();
        } catch (IOException e) {
            return "Error scraping web page: " + e.getMessage();
        }
    }
}
