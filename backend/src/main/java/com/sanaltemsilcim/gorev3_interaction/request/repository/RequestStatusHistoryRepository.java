package com.sanaltemsilcim.gorev3_interaction.request.repository;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestStatusHistoryRepository extends JpaRepository<RequestStatusHistory, Long> {

    List<RequestStatusHistory> findByRequestIdOrderByChangedAtAscIdAsc(Long requestId);
}
