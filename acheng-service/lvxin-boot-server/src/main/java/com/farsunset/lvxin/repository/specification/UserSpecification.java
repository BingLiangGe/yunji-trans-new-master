package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.User;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class UserSpecification implements Specification<User> {

    private final User condition;

    private UserSpecification(User condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (StringUtils.isNotBlank(condition.getAccount())) {
            predicatesList.add(builder.equal(root.get("account").as(String.class), condition.getAccount()));
        }

        if (StringUtils.isNotBlank(condition.getEmail())) {
            predicatesList.add(builder.equal(root.get("email").as(String.class), condition.getEmail()));
        }

        if (StringUtils.isNotBlank(condition.getTelephone())) {
            predicatesList.add(builder.equal(root.get("telephone").as(String.class), condition.getTelephone()));
        }

        if (StringUtils.isNotBlank(condition.getName())) {
            predicatesList.add(builder.like(root.get("name").as(String.class), "%"+condition.getName()+"%"));
        }

        if (StringUtils.isNotBlank(condition.getGender())) {
            predicatesList.add(builder.equal(root.get("gender").as(String.class), condition.getGender()));
        }


        query.where(predicatesList.toArray(new Predicate[0]));
        return query.getRestriction();
    }

    public static UserSpecification of(User condition) {
        return new UserSpecification(condition);
    }


}
