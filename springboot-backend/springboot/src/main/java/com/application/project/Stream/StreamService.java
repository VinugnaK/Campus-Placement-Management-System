package com.application.project.Stream;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StreamService {

    private final StreamRepository streamRepository;
    private final EmployeeRepository employeeRepository;

    public StreamService(StreamRepository streamRepository, EmployeeRepository employeeRepository) {
        this.streamRepository = streamRepository;
        this.employeeRepository = employeeRepository;
    }

    // ================= AUTHENTICATION HELPER =================

    private Employee getLoggedInRecruiter() {
        Integer employeeId = EmployeeContext.get();
        
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee record not found"));

        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only recruiters can manage streams");

        return emp;
    }

    // ================= SERVICE METHODS =================

    @Transactional
    public com.application.project.model.Stream registerNewStream(com.application.project.model.Stream streamModel) {
        getLoggedInRecruiter(); 

        streamRepository.findByStreamNameIgnoreCase(streamModel.getStreamName().trim())
            .ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "Stream '" + streamModel.getStreamName() + "' already exists.");
            });

        Stream entity = new Stream();
        entity.setStreamName(streamModel.getStreamName().trim());

        Stream savedEntity = streamRepository.save(entity);
        return mapToModel(savedEntity);
    }

    /**
     * Operation: fetchAllStreamDetails (DASHBOARD)
     * CHANGE: Added getLoggedInRecruiter() to prevent public viewing
     */
    public List<com.application.project.model.Stream> fetchAllStreamDetails() {
        getLoggedInRecruiter(); // Blocks unauthorized users from seeing the list
        
        return streamRepository.findAll().stream()
                .map(this::mapToModel)
                .collect(Collectors.toList());
    }

    /**
     * Operation: findStreamInformation
     * CHANGE: Added getLoggedInRecruiter()
     */
    public com.application.project.model.Stream findStreamInformation(Integer id) {
        getLoggedInRecruiter(); 

        return streamRepository.findById(id)
                .map(this::mapToModel)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stream not found"));
    }

    @Transactional
    public com.application.project.model.Stream updateStreamDetails(Integer id, com.application.project.model.Stream streamModel) {
        getLoggedInRecruiter(); 

        Stream existing = streamRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stream not found"));

        streamRepository.findByStreamNameIgnoreCase(streamModel.getStreamName().trim())
            .ifPresent(duplicate -> {
                if (!duplicate.getId().equals(id)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Another stream with this name already exists.");
                }
            });

        existing.setStreamName(streamModel.getStreamName().trim());
        return mapToModel(streamRepository.save(existing));
    }

    @Transactional
    public void removeStreamById(Integer id) {
        getLoggedInRecruiter(); 
        
        if (!streamRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stream not found");
        }
        
        streamRepository.deleteById(id);
    }

    // --- MAPPING HELPER ---
    private com.application.project.model.Stream mapToModel(Stream entity) {
        com.application.project.model.Stream model = new com.application.project.model.Stream();
        model.setId(entity.getId());
        model.setStreamName(entity.getStreamName());
        return model;
    }
}