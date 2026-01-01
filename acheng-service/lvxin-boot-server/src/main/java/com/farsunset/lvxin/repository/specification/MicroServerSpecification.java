package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.MicroServer;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class MicroServerSpecification implements Specification<MicroServer> {

    private final MicroServer condition;

    private MicroServerSpecification(MicroServer condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<MicroServer> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (condition.getAccount() != null) {
            predicatesList.add(builder.equal(root.get("account").as(Long.class), condition.getAccount()));
        }

        if (StringUtils.isNotBlank(condition.getName())) {
            predicatesList.add(builder.like(root.get("name").as(String.class), "%"+condition.getName()+"%"));
        }

        query.where(predicatesList.toArray(new Predicate[0]));

        return query.getRestriction();
    }

    public static MicroServerSpecification of(MicroServer condition) {
        return new MicroServerSpecification(condition);
    }


}
