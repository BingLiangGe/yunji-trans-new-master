package com.farsunset.lvxin.repository.specification;


import com.farsunset.lvxin.model.Message;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class MessageSpecification implements Specification<Message> {

    private final Message condition;

    private MessageSpecification(Message condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<Message> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (StringUtils.isNotBlank(condition.getReceiver())) {
            predicatesList.add(builder.equal(root.get("receiver").as(String.class), condition.getReceiver()));
        }

        if (StringUtils.isNotBlank(condition.getSender())) {
            predicatesList.add(builder.equal(root.get("sender").as(String.class), condition.getSender()));
        }

        if (StringUtils.isNotBlank(condition.getAction())) {
            predicatesList.add(builder.equal(root.get("action").as(String.class), condition.getAction()));
        }

        if (StringUtils.isNotBlank(condition.getFormat())) {
            predicatesList.add(builder.equal(root.get("format").as(String.class), condition.getFormat()));
        }

        if (StringUtils.isNotBlank(condition.getState())) {
            predicatesList.add(builder.equal(root.get("state").as(String.class), condition.getState()));
        }

        query.where(predicatesList.toArray(new Predicate[0]));
        query.orderBy(builder.desc(root.get("timestamp").as(Long.class)));

        return query.getRestriction();
    }

    public static MessageSpecification of(Message condition) {
        return new MessageSpecification(condition);
    }


}
