package ma.enset.tp05.services;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.CustomerDTO;
import ma.enset.tp05.entities.Customer;
import ma.enset.tp05.exceptions.BusinessException;
import ma.enset.tp05.exceptions.ResourceNotFoundException;
import ma.enset.tp05.mappers.BankingMapper;
import ma.enset.tp05.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BankingMapper mapper;

    public List<CustomerDTO> findAll() {
        return customerRepository.findAll().stream().map(mapper::toCustomerDTO).toList();
    }

    public List<CustomerDTO> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return customerRepository.search(keyword).stream().map(mapper::toCustomerDTO).toList();
    }

    public CustomerDTO findById(Long id) {
        return mapper.toCustomerDTO(getEntity(id));
    }

    public CustomerDTO create(CustomerDTO dto) {
        if (customerRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BusinessException("Un client avec cet email existe deja");
        }
        Customer customer = mapper.toCustomer(dto);
        return mapper.toCustomerDTO(customerRepository.save(customer));
    }

    public CustomerDTO update(Long id, CustomerDTO dto) {
        Customer customer = getEntity(id);
        customerRepository.findByEmail(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("Un client avec cet email existe deja");
                });
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        return mapper.toCustomerDTO(customerRepository.save(customer));
    }

    public void delete(Long id) {
        customerRepository.delete(getEntity(id));
    }

    public Customer getEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable: " + id));
    }
}
