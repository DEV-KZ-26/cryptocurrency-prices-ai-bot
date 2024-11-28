package com.home.latokenaibot.prices;

import com.home.latokenaibot.DataLoadService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class CoinsPricesLoadServiceImpl implements DataLoadService {

    @Value("${coingecko.api.server}")
    private String server;

    @Value("${coingecko.api.key}")
    private String key;

    @Qualifier("webClientCoinGecko")
    private final WebClient webClient;

    private final VectorStore vectorStore;

    @Override
    public void load() {

    }
}
