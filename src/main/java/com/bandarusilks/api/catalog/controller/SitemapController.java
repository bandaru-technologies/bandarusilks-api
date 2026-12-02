package com.bandarusilks.api.catalog.controller;

import com.bandarusilks.api.catalog.repository.CategoryRepository;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SitemapController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Value("${app.storefront-url:https://bandarusilks-664.netlify.app}")
    private String base;

    @GetMapping(value = "/api/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        add(sb, "/");
        add(sb, "/shop");
        categoryRepository.findAll().forEach(c -> add(sb, "/shop?category=" + c.getSlug()));
        productRepository.findAll().forEach(p -> add(sb, "/products/" + p.getSlug()));
        return sb.append("</urlset>").toString();
    }

    private void add(StringBuilder sb, String path) {
        sb.append("  <url><loc>").append((base + path).replace("&", "&amp;")).append("</loc></url>\n");
    }
}
