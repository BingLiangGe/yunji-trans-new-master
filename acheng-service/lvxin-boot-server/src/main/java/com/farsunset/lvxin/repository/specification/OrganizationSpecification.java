package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.Organization;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class OrganizationSpecification implements Specification<Organization> {

    private final Organization condition;

    private OrganizationSpecification(Organization condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<Organization> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (StringUtils.isNotBlank(condition.getCode())) {
            predicatesList.add(builder.equal(root.get("code").as(String.class), condition.getCode()));
        }

        if (StringUtils.isNotBlank(condition.getParentCode())) {
            predicatesList.add(builder.equal(root.get("parentCode").as(String.class), condition.getParentCode()));
        }

        if (StringUtils.isNotBlank(condition.getName())) {
            predicatesList.add(builder.like(root.get("name").as(String.class), "%"+condition.getName()+"%"));
        }

        query.where(predicatesList.toArray(new Predicate[0]));
        return query.getRestriction();
    }

    public static OrganizationSpecification of(Organization condition) {
        return new OrganizationSpecification(condition);
    }


}
