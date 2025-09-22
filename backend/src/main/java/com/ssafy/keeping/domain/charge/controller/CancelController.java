package com.ssafy.keeping.domain.charge.controller;

import com.ssafy.keeping.domain.charge.dto.request.CancelRequestDto;
import com.ssafy.keeping.domain.charge.dto.response.CancelListResponseDto;
import com.ssafy.keeping.domain.charge.dto.response.CancelResponseDto;
import com.ssafy.keeping.domain.charge.service.CancelService;
import com.ssafy.keeping.domain.idempotency.model.IdempotentResult;
import com.ssafy.keeping.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
@Validated
public class CancelController {

    private final CancelService cancelService;

    /**
     * 취소 가능한 거래 목록 조회 (페이지네이션)
     * 
     * @param customerId 고객 ID
     * @param pageable 페이지네이션 정보 (기본: page=0, size=10, sort=createdAt,desc)
     * @return 취소 가능한 거래 목록
     */
    @GetMapping("/cancel-list")
    public ResponseEntity<ApiResponse<Page<CancelListResponseDto>>> getCancelableTransactions(
            @AuthenticationPrincipal Long customerId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("취소 가능한 거래 목록 조회 요청 - 고객ID: {}, 페이지: {}, 크기: {}",
                customerId, pageable.getPageNumber(), pageable.getPageSize());

        Page<CancelListResponseDto> cancelableTransactions = cancelService
                .getCancelableTransactions(customerId, pageable);
        
        log.info("취소 가능한 거래 목록 조회 완료 - 전체 요소 수: {}, 현재 페이지 요소 수: {}", 
                cancelableTransactions.getTotalElements(), cancelableTransactions.getNumberOfElements());

        return ResponseEntity.ok(
                ApiResponse.success(
                    "취소 가능한 거래 목록 조회가 완료되었습니다.", 
                    HttpStatus.OK.value(), 
                    cancelableTransactions
                )
        );
    }

    /**
     * 카드 결제 취소 처리 (멱등성 적용)
     *
     * @param customerId 고객 ID (JWT에서 추출)
     * @param idempotencyKey 멱등성 키 헤더
     * @param cancelRequestDto 취소 요청 정보 (transactionUniqueNo, cardNo, cvc)
     * @return 취소 처리 결과
     */
    @PostMapping("/payments/cancel")
    public ResponseEntity<ApiResponse<CancelResponseDto>> cancelPayment(
            @AuthenticationPrincipal Long customerId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody @Valid CancelRequestDto cancelRequestDto) {

        log.info("카드 결제 취소 요청 - 고객ID: {}, 거래번호: {}, 카드번호: {}, 멱등키: {}",
                customerId, cancelRequestDto.getTransactionUniqueNo(),
                cancelRequestDto.getCardNo().substring(0, 4) + "****", idempotencyKey);

        IdempotentResult<CancelResponseDto> result = cancelService.cancelPayment(customerId, idempotencyKey, cancelRequestDto);

        CancelResponseDto responseDto = result.getBody();
        HttpStatus httpStatus = result.getHttpStatus();

        String message;
        if (result.isReplay()) {
            message = "이전에 처리된 취소 결과를 반환합니다.";
            log.info("취소 재생 응답 - 취소 거래ID: {}", responseDto.getCancelTransactionId());
        } else if (httpStatus == HttpStatus.ACCEPTED) {
            message = "취소 요청이 처리 중입니다. 잠시 후 다시 시도해주세요.";
            log.info("취소 처리 중 - Retry-After: {}초", result.getRetryAfterSeconds());

            ResponseEntity.BodyBuilder builder = ResponseEntity.status(httpStatus);
            if (result.getRetryAfterSeconds() != null) {
                builder.header("Retry-After", result.getRetryAfterSeconds().toString());
            }
            return builder.body(ApiResponse.success(message, httpStatus.value(), null));
        } else {
            message = "결제 취소가 성공적으로 완료되었습니다.";
            log.info("카드 결제 취소 완료 - 취소 거래ID: {}", responseDto.getCancelTransactionId());
        }

        return ResponseEntity.status(httpStatus)
                .body(ApiResponse.success(message, httpStatus.value(), responseDto));
    }
}