package com.example.demo.transactions.controller;

import jakarta.servlet.http.HttpServletRequest;
import com.example.demo.transactions.dto.TransactionPageResponse;
import com.example.demo.transactions.service.TransactionHistoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private static final String DEFAULT_PAGE = "0";
    private static final String DEFAULT_SIZE = "20";
    private static final int MIN_PAGE = 0;
    private static final int MIN_SIZE = 1;
    private static final int MAX_SIZE = 100;

    private final TransactionHistoryService historyService;

    public TransactionController(TransactionHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public TransactionPageResponse getTransactions(
            @AuthenticationPrincipal String userId,
            HttpServletRequest request,
            @RequestParam(defaultValue = DEFAULT_PAGE) Integer page,
            @RequestParam(defaultValue = DEFAULT_SIZE) Integer size) {
        String rawPage = request.getParameter("page");
        if (rawPage != null && rawPage.isBlank()) {
            throw new InvalidPaginationException("page must be a non-negative integer.");
        }
        String rawSize = request.getParameter("size");
        if (rawSize != null && rawSize.isBlank()) {
            throw new InvalidPaginationException("size must be an integer between 1 and 100.");
        }
        validatePagination(page, size);
        return historyService.getPage(userId, page, size);
    }

    private void validatePagination(Integer page, Integer size) {
        if (page < MIN_PAGE) {
            throw new InvalidPaginationException("page must be a non-negative integer.");
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new InvalidPaginationException("size must be an integer between 1 and 100.");
        }
    }
}
