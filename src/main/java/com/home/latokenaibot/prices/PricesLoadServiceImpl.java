package com.home.latokenaibot.prices;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.prices.model.Coin;
import com.home.latokenaibot.prices.model.CoinPrice;
import com.home.latokenaibot.prices.model.CoinPriceChange;
import com.home.latokenaibot.prices.model.CoinPriceChangeDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service("priceLoader")
@RequiredArgsConstructor
@Log4j2
public class PricesLoadServiceImpl implements DataLoadService {

    @Value("${coingecko.api.server}")
    private String server;

    @Value("${coingecko.api.key}")
    private String key;

    @Qualifier("webClientCoinGecko")
    private final WebClient webClientCoinGecko;

    private final VectorStore vectorStore;

    private final ObjectMapper objectMapper;

    @Override
    public void load() throws JsonProcessingException {
        String coinsListUrl = "/api/v3/coins/list?x_cg_demo_api_key=" + key;
        log.debug("Getting Coingecko coins list by URL {}", server + coinsListUrl);

        ParameterizedTypeReference<List<Coin>> type = new ParameterizedTypeReference<List<Coin>>() {
        };

        List<Coin> coinsList = webClientCoinGecko.get()
                .uri(coinsListUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(type)
                .block();

        String jsonStr = objectMapper.writeValueAsString(coinsList);
        log.debug("Coingecko coins list response: {}", jsonStr.substring(0, 500));

        if (CollectionUtils.isEmpty(coinsList)) {

            return;
        }

        coinsList.forEach(coin -> {
            String coinPriceUrl = "/api/v3/coins/" + coin.getId() + "/market_chart/?vs_currency=usd&days=7&x_cg_demo_api_key=" + key;
            CoinPrice coinPrice = webClientCoinGecko.get()
                    .uri(coinPriceUrl)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(CoinPrice.class)
                    .block();
            try {
                String json = objectMapper.writeValueAsString(coinPrice);
                log.debug("Coingecko coin price response: {}", json.substring(0, 500));

                List<CoinPriceChangeDetails> coinPriceChangeDetails = new ArrayList<>();

                coinPrice.getPrices().forEach(p ->
                        coinPriceChangeDetails.add(CoinPriceChangeDetails.builder()
                                .priceChangeDate(new Date(p.get(0)))
                                .price(new BigDecimal(p.get(1)))
                                .build()));
                CoinPriceChange coinPriceChange = CoinPriceChange.builder()
                        .coinName(coin.getName())
                        .coinPriceChangeDetails(coinPriceChangeDetails)
                        .build();
                String jsonPriceChange = objectMapper.writeValueAsString(coinPriceChange);
                addJsonToVertexStore(jsonPriceChange);
            } catch (JsonProcessingException e) {
                log.error(e);
            }
            try {
                TimeUnit.SECONDS.sleep(2);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void addJsonToVertexStore(String data) {
        JsonReader jsonReader = new JsonReader(new ByteArrayResource(data.getBytes()));
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }
}
