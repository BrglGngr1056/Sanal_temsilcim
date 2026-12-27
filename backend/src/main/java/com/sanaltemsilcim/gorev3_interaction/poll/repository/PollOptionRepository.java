package com.sanaltemsilcim.gorev3_interaction.poll.repository;

import com.sanaltemsilcim.gorev3_interaction.poll.entity.PollOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PollOptionRepository extends JpaRepository<PollOption, Long> {

    Optional<PollOption> findByIdAndPollId(Long id, Long pollId);

    /** Zincirdeki OptionBelongsToPollHandler için ucuz varlık sorgusu. */
    boolean existsByIdAndPollId(Long id, Long pollId);

    List<PollOption> findByPollIdOrderBySortOrderAsc(Long pollId);
}
