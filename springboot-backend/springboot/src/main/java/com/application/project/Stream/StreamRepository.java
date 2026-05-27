package com.application.project.Stream;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StreamRepository extends JpaRepository<Stream, Integer> {

    /**
     * DUPLICATION CHECK: Returns an Optional of the Stream if the name exists.
     * This is used in the Service to check if a name is taken before saving/updating.
     */
    Optional<Stream> findByStreamNameIgnoreCase(String streamName);

    /**
     * EXISTENCE CHECK: A quick boolean check for validation logic.
     */
    boolean existsByStreamNameIgnoreCase(String streamName);

    /**
     * EXACT LOOKUP: Finding a stream by exact name if needed for specific logic.
     */
    Optional<Stream> findByStreamName(String streamName);
}