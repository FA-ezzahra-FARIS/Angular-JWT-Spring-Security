package ma.enset.tp05.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.BankAccountDTO;
import ma.enset.tp05.enums.AccountStatus;
import ma.enset.tp05.services.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Comptes bancaires")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @GetMapping
    @Operation(summary = "Lister ou rechercher les comptes")
    public List<BankAccountDTO> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long customerId
    ) {
        if (customerId != null) {
            return bankAccountService.findByCustomer(customerId);
        }
        return bankAccountService.search(keyword);
    }

    @GetMapping("/{id}")
    public BankAccountDTO findById(@PathVariable Long id) {
        return bankAccountService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccountDTO create(@Valid @RequestBody BankAccountDTO dto) {
        return bankAccountService.create(dto);
    }

    @PatchMapping("/{id}/status")
    public BankAccountDTO updateStatus(@PathVariable Long id, @RequestParam AccountStatus status) {
        return bankAccountService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bankAccountService.delete(id);
    }
}
