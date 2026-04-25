package com.luisandro.InventoryManagement.service;

import com.luisandro.InventoryManagement.auth.AuthenticatedUser;
import com.luisandro.InventoryManagement.dto.AuthDtos.UserProfileResponse;
import com.luisandro.InventoryManagement.dto.MovementDtos.StockMovementRequest;
import com.luisandro.InventoryManagement.dto.MovementDtos.StockMovementResponse;
import com.luisandro.InventoryManagement.exception.ApiException;
import com.luisandro.InventoryManagement.model.MovementType;
import com.luisandro.InventoryManagement.model.Product;
import com.luisandro.InventoryManagement.model.StockMovement;
import com.luisandro.InventoryManagement.model.User;
import com.luisandro.InventoryManagement.repository.StockMovementRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductService productService;
    private final AuthService authService;

    @Transactional
    public StockMovementResponse create(AuthenticatedUser currentUser, StockMovementRequest request) {
        Product product = productService.getRequiredEntity(request.productId());
        User performer = authService.getRequiredUser(currentUser.id());
        MovementType movementType = parseMovementType(request.movementType());

        int currentQuantity = product.getQuantityOnHand();
        int resultingQuantity = switch (movementType) {
            case STOCK_IN, ADJUSTMENT -> currentQuantity + request.quantity();
            case STOCK_OUT -> currentQuantity - request.quantity();
        };

        if (resultingQuantity < 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Insufficient stock for this movement.");
        }

        product.setQuantityOnHand(resultingQuantity);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(movementType);
        movement.setQuantity(request.quantity());
        movement.setResultingQuantity(resultingQuantity);
        movement.setReason(request.reason());
        movement.setPerformedBy(performer);
        stockMovementRepository.save(movement);
        return toResponse(movement);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> listAll() {
        return stockMovementRepository.findAllDetailed().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> byProduct(Long productId) {
        return stockMovementRepository.findDetailedByProductId(productId).stream().map(this::toResponse).toList();
    }

    private MovementType parseMovementType(String value) {
        try {
            return MovementType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid movement type.");
        }
    }

    private StockMovementResponse toResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getMovementType().name(),
                movement.getQuantity(),
                movement.getResultingQuantity(),
                movement.getReason(),
                movement.getCreatedAt(),
                productService.toResponse(movement.getProduct()),
                new UserProfileResponse(
                        movement.getPerformedBy().getId(),
                        movement.getPerformedBy().getEmail(),
                        movement.getPerformedBy().getFullName(),
                        movement.getPerformedBy().getRole().name()
                )
        );
    }
}
