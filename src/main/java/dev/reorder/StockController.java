package dev.reorder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/items")
class StockController {
    private final StockItems items;

    StockController(StockItems items) { this.items = items; }

    record NewItem(@NotBlank @Size(max = 100) String name,
                   @NotNull @PositiveOrZero Integer quantity,
                   @NotNull @PositiveOrZero Integer reorderPoint) {}

    record Count(@NotNull @PositiveOrZero Integer quantity) {}

    @GetMapping
    List<StockItem> list() {
        return items.findAll(Sort.by("name", "id"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StockItem create(@Valid @RequestBody NewItem request) {
        return items.save(new StockItem(request.name(), request.quantity(), request.reorderPoint()));
    }

    @PatchMapping("/{id}")
    StockItem count(@PathVariable long id, @Valid @RequestBody Count request) {
        var item = items.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        item.count(request.quantity());
        return items.saveAndFlush(item);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    void refreshRequired() {}
}
