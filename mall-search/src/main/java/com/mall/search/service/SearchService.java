package com.mall.search.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.mall.search.model.ProductDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final ElasticsearchClient esClient;
    private static final String INDEX_NAME = "mall_products";

    public void indexProduct(ProductDoc doc) {
        try {
            esClient.index(i -> i.index(INDEX_NAME).id(String.valueOf(doc.getSpuId())).document(doc));
        } catch (IOException e) {
            log.error("索引商品失败: spuId={}", doc.getSpuId(), e);
        }
    }

    public void bulkIndex(List<ProductDoc> docs) {
        try {
            BulkRequest.Builder br = new BulkRequest.Builder();
            for (ProductDoc doc : docs) {
                br.operations(op -> op.index(idx -> idx
                        .index(INDEX_NAME)
                        .id(String.valueOf(doc.getSpuId()))
                        .document(doc)));
            }
            esClient.bulk(br.build());
        } catch (IOException e) {
            log.error("批量索引商品失败", e);
        }
    }

    public void deleteProduct(Long spuId) {
        try {
            esClient.delete(d -> d.index(INDEX_NAME).id(String.valueOf(spuId)));
        } catch (IOException e) {
            log.error("删除商品索引失败: spuId={}", spuId, e);
        }
    }

    public List<ProductDoc> search(String keyword, int page, int size, String sort) {
        try {
            SearchResponse<ProductDoc> response = esClient.search(s -> s
                    .index(INDEX_NAME)
                    .from((page - 1) * size)
                    .size(size)
                    .query(q -> q
                            .multiMatch(m -> m
                                    .query(keyword)
                                    .fields("spuName", "description", "brandName", "categoryName")
                            )
                    )
                    .sort(so -> {
                        if ("price_asc".equals(sort)) {
                            return so.field(f -> f.field("minPrice").order(SortOrder.Asc));
                        } else if ("price_desc".equals(sort)) {
                            return so.field(f -> f.field("minPrice").order(SortOrder.Desc));
                        } else if ("sales".equals(sort)) {
                            return so.field(f -> f.field("sales").order(SortOrder.Desc));
                        }
                        return so.score(sc -> sc);
                    })
                    .highlight(h -> h
                            .fields("spuName", hl -> hl.preTags("<em>").postTags("</em>"))
                            .fields("description", hl -> hl.preTags("<em>").postTags("</em>"))
                    ),
                    ProductDoc.class
            );

            List<ProductDoc> result = new ArrayList<>();
            for (Hit<ProductDoc> hit : response.hits().hits()) {
                ProductDoc doc = hit.source();
                if (doc != null) {
                    Map<String, List<String>> highlights = hit.highlight();
                    if (highlights != null && highlights.containsKey("spuName")) {
                        doc.setSpuName(String.join("", highlights.get("spuName")));
                    }
                    result.add(doc);
                }
            }
            return result;
        } catch (IOException e) {
            log.error("搜索失败: keyword={}", keyword, e);
            return List.of();
        }
    }
}
