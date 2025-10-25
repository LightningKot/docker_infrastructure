package com.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.PagedModel;

@Schema(description = "Коллекция пользователей с HATEOAS ссылками")
public class UserCollectionResource extends CollectionModel<UserResource> {

    @Schema(description = "Общее количество пользователей")
    private Long totalCount;

    @Schema(description = "Текущая страница")
    private int currentPage;

    @Schema(description = "Общее количество страниц")
    private int totalPages;

    public UserCollectionResource() {
        super();
    }

    // Геттеры и сеттеры
    public Long getTotalCount() { return totalCount; }
    public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}