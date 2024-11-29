package com.home.latokenaibot.prices;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.Utils;
import com.home.latokenaibot.prices.model.Coin;
import com.home.latokenaibot.prices.model.CoinPrice;
import com.home.latokenaibot.prices.model.CoinPriceChange;
import com.home.latokenaibot.prices.model.CoinPriceChangeDetails;
import com.home.latokenaibot.store.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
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

    @Value("${topcrypto}")
    private String topCryptos;

    @Value("${import.days}")
    private int days;

    @Qualifier("webClientCoinGecko")
    private final WebClient webClientCoinGecko;

    private final VectorStoreService vectorStoreService;

    private final ObjectMapper objectMapper;

    @Override
    public void load() throws JsonProcessingException {
        String coinsListUrl = "/api/v3/coins/list?x_cg_pro_api_key=" + key;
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
        List<String> topCryptoList = Arrays.asList(StringUtils.splitPreserveAllTokens(topCryptos, ","));

        coinsList
                /*.stream()
                .filter(coin -> topCryptoList.contains(coin.getSymbol().toLowerCase()))*/
                .forEach(coin -> {
                    String coinPriceUrl = "/api/v3/coins/" + coin.getId() + "/market_chart/?vs_currency=usd&days=" + days + "&x_cg_pro_api_key=" + key;
                    CoinPrice coinPrice = webClientCoinGecko.get()
                            .uri(coinPriceUrl)
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(CoinPrice.class)
                            .block();
                    try {
                        String json = objectMapper.writeValueAsString(coinPrice);
                        // log.debug("Coingecko coin price response: {}", json.substring(0, 500));

                        List<CoinPriceChangeDetails> coinPriceChangeDetails = new ArrayList<>();

                        coinPrice.getPrices().forEach(p ->
                                coinPriceChangeDetails.add(CoinPriceChangeDetails.builder()
                                        .priceChangeDate(new Date(p.get(0)))
                                        .price(new BigDecimal(p.get(1)))
                                        .build()));
                        CoinPriceChange coinPriceChange = CoinPriceChange.builder()
                                .coinName(coin.getName())
                                .coinSymbol(coin.getSymbol())
                                .coinPriceChangeDetails(coinPriceChangeDetails)
                                .build();
                        String result = convertJsonToText(coinPriceChange);
                        log.debug(result);
                        vectorStoreService.addText(result);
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

    private String convertJsonToText(CoinPriceChange coinPriceChange) {
        String head = "Изменения цены на криптовалюту под названием \"" + coinPriceChange.getCoinName() + "\", код \"" +
                coinPriceChange.getCoinSymbol() + "\" за последние " + days + " дней:\n";
        StringBuilder stringBuilder = new StringBuilder();
        coinPriceChange.getCoinPriceChangeDetails().forEach(d ->
                stringBuilder.append("Дата изменения цены: " + Utils.getDate(d.getPriceChangeDate()) + ", " + " цена: " + d.getPrice() +
                        ", валюта: USD.\n"));
        return head + stringBuilder;
    }
}
