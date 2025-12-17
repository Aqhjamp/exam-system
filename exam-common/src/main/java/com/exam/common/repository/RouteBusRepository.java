// RouteBusRepository.java
package com.exam.common.repository;

import com.exam.common.entity.RouteBus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteBusRepository extends JpaRepository<RouteBus, Long> {
    @Query("SELECT rb FROM RouteBus rb WHERE rb.bus.id = :busId")
    List<RouteBus> findByBusId(@Param("busId") Long busId);
}