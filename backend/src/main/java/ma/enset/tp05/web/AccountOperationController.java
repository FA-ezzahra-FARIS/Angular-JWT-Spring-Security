package ma.enset.tp05.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.AccountOperationDTO;
import ma.enset.tp05.services.AccountOperationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
@Tag(name = "Operations bancaires")
public class AccountOperationController {

    private final AccountOperationService operationService;

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Historique des operations d'un compte")
    public List<AccountOperationDTO> findByAccount(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return operationService.findByAccount(accountId, page, size);
    }

    @GetMapping("/{id}")
    public AccountOperationDTO findById(@PathVariable Long id) {
        return operationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountOperationDTO create(@Valid @RequestBody AccountOperationDTO dto) {
        return operationService.create(dto);
    }
}
