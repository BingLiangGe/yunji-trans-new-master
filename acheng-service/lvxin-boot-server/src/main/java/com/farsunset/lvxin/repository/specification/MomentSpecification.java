package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.Moment;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class MomentSpecification implements Specification<Moment> {

    private final Moment condition;

    private MomentSpecification(Moment condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<Moment> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (StringUtils.isNotBlank(condition.getAccount())) {
            predicatesList.add(builder.equal(root.get("account").as(String.class), condition.getAccount()));
        }

        if (StringUtils.isNotBlank(condition.getType())) {
            predicatesList.add(builder.equal(root.get("type").as(String.class), condition.getType()));
        }

        query.where(predicatesList.toArray(new Predicate[0]));
        query.orderBy(builder.desc(root.get("timestamp").as(Long.class)));

        return query.getRestriction();
    }

    public static MomentSpecification of(Moment condition) {
        return new MomentSpecification(condition);
    }


}
