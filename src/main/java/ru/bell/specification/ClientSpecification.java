package ru.bell.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.Client;

public class ClientSpecification implements Specification<Client> {

    private ClientCriteria clientCriteria;

    public ClientSpecification(ClientCriteria clientCriteria) {
        this.clientCriteria = clientCriteria;
    }

    @Override
    public Predicate toPredicate(Root<Client> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        Predicate result = null;
        if (clientCriteria.getFio() != null && !clientCriteria.getFio().isBlank()) {
            result = criteriaBuilder.equal(root.get("fio"), clientCriteria.getFio());
        }
        if (clientCriteria.getPassport() != null && !clientCriteria.getPassport().isBlank()) {
            Predicate predicate = criteriaBuilder.equal(root.get("passport"), clientCriteria.getPassport());
            result = (result == null) ? predicate : criteriaBuilder.and(result, predicate);
        }
        if (clientCriteria.getPhone() != null && !clientCriteria.getPhone().isBlank()) {
            Predicate predicate = criteriaBuilder.equal(root.get("phone"), clientCriteria.getPhone());
            result = (result == null) ? predicate : criteriaBuilder.and(result, predicate);
        }
        return result;
    }
}
