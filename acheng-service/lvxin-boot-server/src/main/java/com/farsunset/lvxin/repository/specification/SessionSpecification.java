package com.farsunset.lvxin.repository.specification;


import com.farsunset.cim.sdk.server.model.CIMSession;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class SessionSpecification implements Specification<CIMSession> {

    private final CIMSession condition;

    private SessionSpecification(CIMSession condition) {
        this.condition = condition;
    }

    @Override
    public Predicate toPredicate(Root<CIMSession> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

        List<Predicate> predicatesList = new ArrayList<>();

        if (StringUtils.isNotBlank(condition.getAccount())) {
            predicatesList.add(builder.equal(root.get("account").as(String.class), condition.getAccount()));
        }

        if (StringUtils.isNotBlank(condition.getNid())) {
            predicatesList.add(builder.equal(root.get("nid").as(String.class), condition.getNid()));
        }

        if (StringUtils.isNotBlank(condition.getChannel())) {
            predicatesList.add(builder.equal(root.get("channel").as(String.class), condition.getChannel()));
        }

        if (StringUtils.isNotBlank(condition.getDeviceId())) {
            predicatesList.add(builder.equal(root.get("deviceId").as(String.class), condition.getDeviceId()));
        }

        if (StringUtils.isNotBlank(condition.getDeviceModel())) {
            predicatesList.add(builder.like(root.get("deviceModel").as(String.class), "%"+condition.getDeviceModel()+"%"));
        }

        if (StringUtils.isNotBlank(condition.getClientVersion())) {
            predicatesList.add(builder.equal(root.get("clientVersion").as(String.class), condition.getClientVersion()));
        }

        if (StringUtils.isNotBlank(condition.getSystemVersion())) {
            predicatesList.add(builder.equal(root.get("systemVersion").as(String.class), condition.getSystemVersion()));
        }

        predicatesList.add(builder.equal(root.get("state").as(Integer.class), condition.getState()));

        query.where(predicatesList.toArray(new Predicate[0]));
        query.orderBy(builder.desc(root.get("bindTime").as(Long.class)));

        return query.getRestriction();
    }

    public static SessionSpecification of(CIMSession condition) {
        return new SessionSpecification(condition);
    }


}
