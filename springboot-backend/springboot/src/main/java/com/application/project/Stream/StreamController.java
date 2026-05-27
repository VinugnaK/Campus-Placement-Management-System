package com.application.project.Stream;

import com.application.project.api.StreamsApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class StreamController implements StreamsApi {

    @Autowired
    private StreamService streamService;

    /**
     * Operation: RegisterNewStream
     * Purpose: Saves a new stream (e.g., B.Tech, M.Tech) to the database.
     */
    @Override
    public ResponseEntity<com.application.project.model.Stream> registerNewStream(com.application.project.model.Stream streamModel) {
        com.application.project.model.Stream saved = streamService.registerNewStream(streamModel);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    /**
     * Operation: FetchAllStreamDetails
     * Purpose: Retrieves all streams to populate the management table.
     */
    @Override
    public ResponseEntity<List<com.application.project.model.Stream>> fetchAllStreamDetails() {
        return ResponseEntity.ok(streamService.fetchAllStreamDetails());
    }

    /**
     * Operation: RemoveStreamById
     * Purpose: Deletes a stream record when the trash icon is clicked.
     */
    @Override
    public ResponseEntity<Void> removeStreamById(Integer id) {
        streamService.removeStreamById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Operation: FindStreamInformation
     * Purpose: Fetches data for a single stream by its ID.
     */
    @Override
    public ResponseEntity<com.application.project.model.Stream> findStreamInformation(Integer id) {
        com.application.project.model.Stream streamModel = streamService.findStreamInformation(id);
        if (streamModel != null) {
            return ResponseEntity.ok(streamModel);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Operation: UpdateStreamDetails
     * Purpose: Updates an existing stream's information.
     */
    @Override
    public ResponseEntity<com.application.project.model.Stream> updateStreamDetails(Integer id, com.application.project.model.Stream streamModel) {
        com.application.project.model.Stream updated = streamService.updateStreamDetails(id, streamModel);
        return ResponseEntity.ok(updated);
    }
}