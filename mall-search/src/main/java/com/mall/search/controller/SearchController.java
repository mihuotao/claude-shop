package com.mall.search.controller;

import com.mall.common.result.Result;
import com.mall.search.model.ProductDoc;
import com.mall.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/product")
    public Result<List<ProductDoc>> search(@RequestParam String keyword,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(defaultValue = "") String sort) {
        return Result.ok(searchService.search(keyword, page, size, sort));
    }

    @PostMapping("/index")
    public Result<Void> index(@RequestBody ProductDoc doc) {
        searchService.indexProduct(doc);
        return Result.ok();
    }

    @DeleteMapping("/index/{spuId}")
    public Result<Void> delete(@PathVariable Long spuId) {
        searchService.deleteProduct(spuId);
        return Result.ok();
    }
}
