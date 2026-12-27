package com.sanaltemsilcim.gorev3_interaction.poll.repository;

import com.sanaltemsilcim.gorev3_interaction.poll.entity.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PollVoteRepository extends JpaRepository<PollVote, Long> {

    boolean existsByPollIdAndVoterId(Long pollId, Long voterId);

    @Query("""
            select v.option.id as optionId, count(v) as voteCount
            from PollVote v
            where v.poll.id = :pollId
            group by v.option.id
            """)
    List<OptionVoteCount> countVotesByOption(@Param("pollId") Long pollId);

    interface OptionVoteCount {
        Long getOptionId();

        long getVoteCount();
    }
}
