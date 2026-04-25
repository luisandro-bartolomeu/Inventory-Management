package com.luisandro.InventoryManagement.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luisandro.InventoryManagement.annotation.Idempotent;
import com.luisandro.InventoryManagement.auth.AuthenticatedUser;
import com.luisandro.InventoryManagement.exception.ApiException;
import com.luisandro.InventoryManagement.model.IdempotencyRecord;
import com.luisandro.InventoryManagement.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
public class IdempotencyAspect {

    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(idempotent)")
    public Object applyIdempotency(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        String key = request.getHeader("Idempotency-Key");
        if (key == null || key.isBlank()) {
            return joinPoint.proceed();
        }

        String actor = resolveActor();
        String requestHash = hash(objectMapper.writeValueAsString(joinPoint.getArgs()));
        var existing = idempotencyService.find(actor, key, request.getMethod(), request.getRequestURI());
        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();
            if (!record.getRequestHash().equals(requestHash)) {
                throw new ApiException(HttpStatus.CONFLICT, "Idempotency key already used with a different payload.");
            }
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            return objectMapper.readValue(record.getResponseBody(), signature.getMethod().getReturnType());
        }

        Object result = joinPoint.proceed();
        if (result != null) {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setActor(actor);
            record.setIdempotencyKey(key);
            record.setHttpMethod(request.getMethod());
            record.setRequestPath(request.getRequestURI());
            record.setRequestHash(requestHash);
            record.setResponseStatus(result instanceof ResponseEntity<?> response ? response.getStatusCode().value() : 200);
            record.setResponseBody(objectMapper.writeValueAsString(result));
            record.setContentType("application/json");
            idempotencyService.save(record);
        }
        return result;
    }

    private String resolveActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user.email();
        }
        return "anonymous";
    }

    private String hash(String payload) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(payload.getBytes(StandardCharsets.UTF_8)));
    }
}
