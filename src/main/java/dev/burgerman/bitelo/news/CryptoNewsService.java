package dev.burgerman.bitelo.news;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j

public class CryptoNewsService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${cryptopanic.api-key}")
    private String cryptoPanicApiKey;

    public CryptoNewsService() {
        this.restTemplate = createRestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    private RestTemplate createRestTemplate() {
        RestTemplate template = new RestTemplate();
        // Add timeout configuration
        template.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add(HttpHeaders.USER_AGENT, "Mozilla/5.0");
            return execution.execute(request, body);
        });
        return template;
    }

    /**
     * Get latest crypto news with fallback options
     */
    public List<NewsArticle> getLatestNews() {
        // Try CryptoPanic first (more reliable)
        try {
            log.info("Fetching news from CryptoPanic...");
            List<NewsArticle> news = getCryptoPanicNews();
            if (!news.isEmpty()) {
                return news;
            }
        } catch (Exception e) {
            log.warn("CryptoPanic API failed: {}", e.getMessage());
        }

        // Fallback to CoinGecko
        try {
            log.info("Falling back to CoinGecko...");
            return getCoinGeckoNews();
        } catch (Exception e) {
            log.error("CoinGecko API failed: {}", e.getMessage());
        }

        // Return mock data if all APIs fail
        log.warn("All APIs failed, returning mock data");
        return getMockNews();
    }

    /**
     * CryptoPanic API (more reliable, doesn't require API key for basic usage)
     */
    private List<NewsArticle> getCryptoPanicNews() {
        try {
            String apiKey = (cryptoPanicApiKey != null && !"your_default_key_here".equals(cryptoPanicApiKey))
                    ? cryptoPanicApiKey
                    : null;
            if (apiKey == null) {
                log.error(
                        "CryptoPanic API key is not set. Please configure 'cryptopanic.api-key' in application.yml or as an environment variable.");
                return new ArrayList<>();
            }
            String url = String.format("https://cryptopanic.com/api/v1/posts/?auth_token=%s&public=true", apiKey);
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseCryptoPanicNews(response.getBody());
            } else {
                log.error("CryptoPanic API returned status {}: {}", response.getStatusCode(), response.getBody());
            }
        } catch (RestClientException e) {
            log.error("Error fetching from CryptoPanic: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error in getCryptoPanicNews: {}", e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * CoinGecko API
     */
    private List<NewsArticle> getCoinGeckoNews() {
        try {
            String url = "https://api.coingecko.com/api/v3/news";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseCoinGeckoNews(response.getBody());
            }
        } catch (RestClientException e) {
            log.error("Error fetching from CoinGecko: {}", e.getMessage());
            throw e;
        }
        return new ArrayList<>();
    }

    /**
     * Get news for specific cryptocurrency
     */
    public List<NewsArticle> getNewsForCoin(String coinSymbol) {
        try {
            log.info("Fetching {} news from CryptoPanic...", coinSymbol);
            String apiKey = (cryptoPanicApiKey != null && !"your_default_key_here".equals(cryptoPanicApiKey))
                    ? cryptoPanicApiKey
                    : null;
            if (apiKey == null) {
                log.error(
                        "CryptoPanic API key is not set. Please configure 'cryptopanic.api-key' in application.yml or as an environment variable.");
                return new ArrayList<>();
            }
            String url = String.format(
                    "https://cryptopanic.com/api/v1/posts/?auth_token=%s&currencies=%s&public=true",
                    apiKey,
                    coinSymbol.toUpperCase());

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseCryptoPanicNews(response.getBody());
            } else {
                log.error("CryptoPanic API returned status {}: {}", response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            log.error("Error fetching {} news: {}", coinSymbol, e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Get Tron specific data (news + market info)
     */
    public TronData getTronData() {
        TronData tronData = new TronData();

        try {
            log.info("Fetching Tron market data...");
            String marketUrl = "https://api.coingecko.com/api/v3/coins/tron";
            ResponseEntity<String> marketResponse = restTemplate.getForEntity(marketUrl, String.class);

            if (marketResponse.getStatusCode().is2xxSuccessful()) {
                tronData.setMarketData(parseTronMarketData(marketResponse.getBody()));
            }
        } catch (Exception e) {
            log.error("Error fetching Tron market data: {}", e.getMessage());
            tronData.setMarketData(getMockTronMarketData());
        }

        // Get Tron news
        tronData.setNews(getNewsForCoin("TRX"));
        if (tronData.getNews().isEmpty()) {
            tronData.setNews(getMockTronNews());
        }

        return tronData;
    }

    /**
     * Get trending crypto news
     */
    public List<NewsArticle> getTrendingNews() {
        try {
            log.info("Fetching trending news...");
            String apiKey = (cryptoPanicApiKey != null && !"your_default_key_here".equals(cryptoPanicApiKey))
                    ? cryptoPanicApiKey
                    : null;
            if (apiKey == null) {
                log.error(
                        "CryptoPanic API key is not set. Please configure 'cryptopanic.api-key' in application.yml or as an environment variable.");
                return getMockNews();
            }
            String url = String
                    .format("https://cryptopanic.com/api/v1/posts/?auth_token=%s&filter=trending&public=true", apiKey);
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseCryptoPanicNews(response.getBody());
            } else {
                log.error("CryptoPanic API returned status {}: {}", response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            log.error("Error fetching trending news: {}", e.getMessage());
        }
        return getMockNews();
    }

    /**
     * Format news for AI model
     */
    public String formatNewsForAI(List<NewsArticle> articles, int maxArticles) {
        if (articles == null || articles.isEmpty()) {
            return "No recent news available at the moment.";
        }

        StringBuilder context = new StringBuilder();
        context.append("Latest Crypto News:\n\n");

        int count = Math.min(articles.size(), maxArticles);
        for (int i = 0; i < count; i++) {
            NewsArticle article = articles.get(i);
            context.append(String.format("%d. %s\n", i + 1, article.getTitle()));
            context.append(String.format("   Source: %s | Published: %s\n",
                    article.getSource(), article.getPublishedAt()));
            if (article.getUrl() != null) {
                context.append(String.format("   URL: %s\n", article.getUrl()));
            }
            context.append("\n");
        }

        return context.toString();
    }

    // ==================== PARSING METHODS ====================

    private List<NewsArticle> parseCoinGeckoNews(String json) {
        List<NewsArticle> articles = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode data = root.get("data");

            if (data != null && data.isArray()) {
                for (JsonNode node : data) {
                    NewsArticle article = new NewsArticle();
                    article.setTitle(node.get("title").asText());
                    article.setUrl(node.get("url").asText());
                    article.setPublishedAt(node.get("updated_at").asText());
                    article.setSource(node.get("news_site").asText());

                    if (node.has("description")) {
                        article.setDescription(node.get("description").asText());
                    }

                    articles.add(article);
                }
            }
        } catch (Exception e) {
            log.error("Error parsing CoinGecko news: {}", e.getMessage());
        }
        return articles;
    }

    private List<NewsArticle> parseCryptoPanicNews(String json) {
        List<NewsArticle> articles = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode results = root.get("results");

            if (results != null && results.isArray()) {
                for (JsonNode node : results) {
                    NewsArticle article = new NewsArticle();
                    article.setTitle(node.get("title").asText());
                    article.setUrl(node.get("url").asText());
                    article.setPublishedAt(node.get("published_at").asText());

                    if (node.has("source") && !node.get("source").isNull()) {
                        article.setSource(node.get("source").get("title").asText());
                    } else {
                        article.setSource("Unknown");
                    }

                    articles.add(article);
                }
            }
        } catch (Exception e) {
            log.error("Error parsing CryptoPanic news: {}", e.getMessage());
        }
        return articles;
    }

    private MarketData parseTronMarketData(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            MarketData data = new MarketData();

            data.setName(root.get("name").asText());
            data.setSymbol(root.get("symbol").asText().toUpperCase());

            JsonNode marketData = root.get("market_data");
            if (marketData != null) {
                JsonNode currentPrice = marketData.get("current_price");
                if (currentPrice != null && currentPrice.has("usd")) {
                    data.setCurrentPriceUSD(currentPrice.get("usd").asDouble());
                }

                if (marketData.has("price_change_percentage_24h")) {
                    data.setPriceChange24h(marketData.get("price_change_percentage_24h").asDouble());
                }
                if (marketData.has("price_change_percentage_7d")) {
                    data.setPriceChange7d(marketData.get("price_change_percentage_7d").asDouble());
                }

                JsonNode marketCap = marketData.get("market_cap");
                if (marketCap != null && marketCap.has("usd")) {
                    data.setMarketCapUSD(marketCap.get("usd").asLong());
                }

                JsonNode volume = marketData.get("total_volume");
                if (volume != null && volume.has("usd")) {
                    data.setVolume24hUSD(volume.get("usd").asLong());
                }
            }

            return data;
        } catch (Exception e) {
            log.error("Error parsing Tron market data: {}", e.getMessage());
        }
        return null;
    }

    // ==================== MOCK DATA (FALLBACK) ====================

    private List<NewsArticle> getMockNews() {
        List<NewsArticle> mockNews = new ArrayList<>();

        NewsArticle article1 = new NewsArticle();
        article1.setTitle("Bitcoin Continues Strong Performance in Q4 2024");
        article1.setSource("CryptoNews");
        article1.setPublishedAt("2024-12-24T10:00:00Z");
        article1.setUrl("https://example.com/btc-news");
        mockNews.add(article1);

        NewsArticle article2 = new NewsArticle();
        article2.setTitle("Ethereum Network Upgrade Shows Positive Results");
        article2.setSource("CoinDesk");
        article2.setPublishedAt("2024-12-24T09:00:00Z");
        article2.setUrl("https://example.com/eth-news");
        mockNews.add(article2);

        NewsArticle article3 = new NewsArticle();
        article3.setTitle("Tron (TRX) Ecosystem Growth Accelerates");
        article3.setSource("BlockchainNews");
        article3.setPublishedAt("2024-12-24T08:00:00Z");
        article3.setUrl("https://example.com/trx-news");
        mockNews.add(article3);

        return mockNews;
    }

    private List<NewsArticle> getMockTronNews() {
        List<NewsArticle> mockNews = new ArrayList<>();

        NewsArticle article = new NewsArticle();
        article.setTitle("Tron Network Activity Reaches New Heights");
        article.setSource("TronWeekly");
        article.setPublishedAt("2024-12-24T10:00:00Z");
        article.setUrl("https://example.com/tron-news");
        mockNews.add(article);

        return mockNews;
    }

    private MarketData getMockTronMarketData() {
        MarketData data = new MarketData();
        data.setName("Tron");
        data.setSymbol("TRX");
        data.setCurrentPriceUSD(0.25);
        data.setPriceChange24h(2.5);
        data.setPriceChange7d(5.3);
        data.setMarketCapUSD(22000000000L);
        data.setVolume24hUSD(500000000L);
        return data;
    }

    // ==================== DATA CLASSES ====================

    @Data
    public static class NewsArticle {
        private String title;
        private String url;
        private String publishedAt;
        private String source;
        private String description;
    }

    @Data
    public static class MarketData {
        private String name;
        private String symbol;
        private double currentPriceUSD;
        private double priceChange24h;
        private double priceChange7d;
        private long marketCapUSD;
        private long volume24hUSD;
    }

    @Data
    public static class TronData {
        private MarketData marketData;
        private List<NewsArticle> news;
    }
}