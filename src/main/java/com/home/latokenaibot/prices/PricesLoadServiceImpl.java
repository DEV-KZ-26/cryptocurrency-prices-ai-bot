package com.home.latokenaibot.prices;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.prices.model.Coin;
import com.home.latokenaibot.prices.model.CoinPrice;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service("priceLoader")
@RequiredArgsConstructor
@Log4j2
public class PricesLoadServiceImpl implements DataLoadService {

    @Value("${coingecko.api.server}")
    private String server;

    @Value("${coingecko.api.key}")
    private String key;

    @Qualifier("webClientCoinGecko")
    private final WebClient webClient;

    private final VectorStore vectorStore;

    private final ObjectMapper objectMapper;

    @Override
    public void load() throws JsonProcessingException {
        String coinsListUrl = "/api/v3/coins/list?x_cg_demo_api_key=" + key;
        log.debug("Getting Coingecko coins list by URL {}", server + coinsListUrl);

        ParameterizedTypeReference<List<Coin>> type = new ParameterizedTypeReference<List<Coin>>() {
        };

        List<Coin> coinsList = webClient.get()
                .uri(coinsListUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(type)
                .block();

        String jsonStr = objectMapper.writeValueAsString(coinsList);
        log.debug("Coingecko coins list response: {}", jsonStr);

        if (CollectionUtils.isEmpty(coinsList)) {

            return;
        }

        coinsList.forEach(c -> {
            String coinPriceUrl = "/api/v3/coins/" + c.getId() + "/market_chart/?vs_currency=usd&days=7&x_cg_demo_api_key=" + key;
            CoinPrice coinPrice = webClient.get()
                    .uri(coinPriceUrl)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(CoinPrice.class)
                    .block();
            try {
                String json = objectMapper.writeValueAsString(coinPrice);
                log.debug("Coingecko coin price response: {}", jsonStr);
            } catch (JsonProcessingException e) {
                log.error(e);
            }
        });
    }
}
