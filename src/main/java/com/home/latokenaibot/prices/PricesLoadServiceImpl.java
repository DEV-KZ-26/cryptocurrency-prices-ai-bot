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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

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

    private ZoneId KZ = ZoneId.of("Asia/Almaty");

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
        log.debug("Total coins {}", coinsList.size());
        log.debug("Filter for coins {}", topCryptoList);

        coinsList.stream()
                .filter(coin -> CollectionUtils.isNotEmpty(topCryptoList) ? topCryptoList.contains(coin.getId()) : true)
                .forEach(coin -> {
                    String coinPriceUrl = "/api/v3/coins/" + coin.getId() + "/market_chart/?vs_currency=usd&days=" + days + "&x_cg_pro_api_key=" + key;
                    CoinPrice coinPrice = webClientCoinGecko.get()
                            .uri(coinPriceUrl)
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(CoinPrice.class)
                            .block();
                    List<CoinPriceChangeDetails> coinPriceChangeDetails = new ArrayList<>();

                    if (coinPrice == null) {

                        return;
                    }

                    coinPrice.getPrices().forEach(p ->
                            coinPriceChangeDetails.add(CoinPriceChangeDetails.builder()
                                    .priceChangeDate(new Date(p.get(0)))
                                    .price(new BigDecimal(p.get(1)))
                                    .build()));
                    CoinPriceChange coinPriceChange = CoinPriceChange.builder()
                            .coin(coin)
                            .coinPriceChangeDetails(coinPriceChangeDetails)
                            .build();

                    aggregateDatesForCoinPriceChanges(coinPriceChange);

                    String result = convertJsonToText(coinPriceChange);
                    log.debug("Adding data to Vector store:\n {}", result);

                    vectorStoreService.addText(result);

                    try {
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    private String convertJsonToText(CoinPriceChange coinPriceChange) {
        String head = "Изменения цены на криптовалюту под названием \"" + coinPriceChange.getCoin().getName() + "\", ID \"" +
                coinPriceChange.getCoin().getId() + "\", код \"" + coinPriceChange.getCoin().getSymbol() + "\":\n";
        StringBuilder stringBuilder = new StringBuilder();
        AtomicInteger i = new AtomicInteger();
        coinPriceChange.getCoinPriceChangeDetails().forEach(d ->
                stringBuilder.append("День " + i.incrementAndGet() + ", дата изменения цены: " + Utils.getDate(d.getPriceChangeDate()) + ", " + " цена: " + d.getPrice() +
                        ", валюта: USD\n"));
        return head + stringBuilder;
    }

    private void aggregateDatesForCoinPriceChanges(CoinPriceChange coinPriceChange) {
        List<CoinPriceChangeDetails> coinPriceChangeDetails = new ArrayList<>();
        coinPriceChange.getCoinPriceChangeDetails().forEach(c -> {
            var subList = coinPriceChange.getCoinPriceChangeDetails().stream()
                    .filter(c1 -> {
                        LocalDate d1 = LocalDate.ofInstant(c.getPriceChangeDate().toInstant(), KZ);
                        LocalDate d2 = LocalDate.ofInstant(c1.getPriceChangeDate().toInstant(), KZ);
                        return d1.isEqual(d2);
                    }).toList();
            coinPriceChangeDetails.add(subList.get(subList.size() - 1));
        });
        coinPriceChange.getCoinPriceChangeDetails().retainAll(coinPriceChangeDetails);
        // log.debug("Prices change list after filter {}", coinPriceChange.getCoinPriceChangeDetails());
    }
}
