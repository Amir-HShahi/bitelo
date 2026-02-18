package dev.burgerman.bitelo.tron.client;

import java.util.Map;

public interface BlockChainNode {
    <T> T get(String endpoint, Class<T> responseType);

    <T> T get(String endpoint, Map<String, String> params, Class<T> responseType);

    <T> T post(String endpoint, Object request, Class<T> responseType);
}
