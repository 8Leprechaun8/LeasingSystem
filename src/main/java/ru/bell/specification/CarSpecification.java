package ru.bell.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import ru.bell.dto.CarCriteria;
import ru.bell.entity.Car;

public class CarSpecification implements Specification<Car> {

    private CarCriteria carCriteria;

    public CarSpecification(CarCriteria carCriteria) {
        this.carCriteria = carCriteria;
    }

    @Override
    public Predicate toPredicate(Root<Car> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        Predicate result = null;
        if (carCriteria.getVin() != null && !carCriteria.getVin().isBlank()) {
            result = criteriaBuilder.equal(root.get("vin"), carCriteria.getVin());
        }
        if (carCriteria.getBrand() != null && !carCriteria.getBrand().isBlank()) {
            Predicate predicate = criteriaBuilder.equal(root.get("brand"), carCriteria.getBrand());
            result = (result == null) ? predicate : criteriaBuilder.and(result, predicate);
        }
        if (carCriteria.getModel() != null && !carCriteria.getModel().isBlank()) {
            Predicate predicate = criteriaBuilder.equal(root.get("model"), carCriteria.getModel());
            result = (result == null) ? predicate : criteriaBuilder.and(result, predicate);
        }
        if (carCriteria.getYear() != null && carCriteria.getYear() != 0) {
            Predicate predicate = criteriaBuilder.equal(root.get("year"), carCriteria.getYear());
            result = (result == null) ? predicate : criteriaBuilder.and(result, predicate);
        }
        return result;
    }
}
