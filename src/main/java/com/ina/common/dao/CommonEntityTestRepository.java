package com.ina.common.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ina.common.dao.entity.CommonEntityTest;

@Repository
public interface CommonEntityTestRepository extends JpaRepository<CommonEntityTest, Integer> {


}
