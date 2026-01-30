package com.seamless.security.sample.travel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.seamless.security.sample.travel.model.TravelKnowledgeEntity;

/**
 * @author William Qin
 **/
@Repository
public interface TravelKnowledgeRepository extends JpaRepository<TravelKnowledgeEntity, Long> {

}
