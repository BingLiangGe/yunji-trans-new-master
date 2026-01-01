package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.Group;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class GroupSpecification implements Specification<Group> {

    private final Group condition;

    private GroupSpecification(Group condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<Group> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (condition.getId() != null) {
            predicatesList.add(builder.equal(root.get("id").as(Long.class), condition.getId()));
        }

        if (StringUtils.isNotBlank(condition.getFounder())) {
            predicatesList.add(builder.equal(root.get("founder").as(String.class), condition.getFounder()));
        }

        if (StringUtils.isNotBlank(condition.getCategory())) {
            predicatesList.add(builder.equal(root.get("category").as(String.class), condition.getCategory()));
        }

        if (StringUtils.isNotBlank(condition.getName())) {
            predicatesList.add(builder.like(root.get("name").as(String.class), "%"+condition.getName()+"%"));
        }

        query.where(predicatesList.toArray(new Predicate[0]));
        query.orderBy(builder.desc(root.get("id").as(Long.class)));

        return query.getRestriction();
    }

    public static GroupSpecification of(Group condition) {
        return new GroupSpecification(condition);
    }


}
