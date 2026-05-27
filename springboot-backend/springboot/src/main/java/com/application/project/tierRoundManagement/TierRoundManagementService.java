package com.application.project.tierRoundManagement;

import com.application.project.tier.Tier;
import com.application.project.tier.TierRepository;
import com.application.project.TierRound.TierRound;
import com.application.project.TierRound.TierRoundRepository;
import com.application.project.TierTotalRound.TierTotalRound;
import com.application.project.TierTotalRound.TierTotalRoundRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.RoundResponse;
import com.application.project.model.TierFullResponse;
import com.application.project.model.TierResponse;
import com.application.project.DetailedRound.DetailedRound;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.model.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TierRoundManagementService {

    private final TierRepository tierRepository;
    private final TierRoundRepository tierRoundRepository;
    private final TierTotalRoundRepository tierTotalRoundRepository;
    private final EmployeeRepository employeeRepository;

    public TierRoundManagementService(
            TierRepository tierRepository,
            TierRoundRepository tierRoundRepository,
            TierTotalRoundRepository tierTotalRoundRepository,
            EmployeeRepository employeeRepository) {

        this.tierRepository = tierRepository;
        this.tierRoundRepository = tierRoundRepository;
        this.tierTotalRoundRepository = tierTotalRoundRepository;
        this.employeeRepository = employeeRepository;
    }

    // ================= AUTH CHECK =================
    private void validateRecruiterAccess() {

        Integer employeeId = EmployeeContext.get();

        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee creator = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(creator.getEmployeeStatus().getDesignation()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can manage tiers");
    }
    // =================================================


    public List<TierFullResponse> getAllTiers() {

        validateRecruiterAccess();

        return tierRepository.findAll().stream().map(tier -> {

            TierTotalRound totalRound =
                    tierTotalRoundRepository
                            .findByTier_Id(tier.getId())
                            .orElse(null);

            List<TierRound> tierRounds = new ArrayList<>();

            if (totalRound != null) {
                tierRounds =
                        tierRoundRepository
                                .findByTierTotalRound_IdOrderByRoundOrderAsc(totalRound.getId());
            }

            TierFullResponse response = new TierFullResponse();
            response.setTierId(tier.getId());
            response.setTierNumber(tier.getTierNumber());
            response.setTotalRounds(
                    totalRound != null ? totalRound.getTotalRounds() : 0
            );

            List<RoundResponse> roundResponses =
                    tierRounds.stream().map(tr -> {

                        RoundResponse r = new RoundResponse();
                        r.setTierRoundId(Long.valueOf(tr.getId()));
                        r.setRoundName(tr.getDetailedRound().getRoundName());
                        r.setRoundOrder(tr.getRoundOrder());

                        return r;

                    }).collect(Collectors.toList());

            response.setRounds(roundResponses);

            return response;

        }).collect(Collectors.toList());
    }

    public TierResponse createTier(TierRequest request) {

        validateRecruiterAccess();

        Tier tier = new Tier();
        tier.setTierNumber(request.getTierNumber());
        tier = tierRepository.save(tier);

        TierTotalRound totalRound = new TierTotalRound();
        totalRound.setTier(tier);
        totalRound.setTotalRounds(0);
        tierTotalRoundRepository.save(totalRound);

        TierResponse response = new TierResponse();
        response.setTierNumber(tier.getTierNumber());

        return response;
    }

    public void deleteTier(Long tierId) {

        validateRecruiterAccess();

        TierTotalRound totalRound =
                tierTotalRoundRepository
                        .findByTier_Id(tierId.intValue())
                        .orElseThrow(() -> new RuntimeException("Tier not found"));

        List<TierRound> rounds =
                tierRoundRepository
                        .findByTierTotalRound_IdOrderByRoundOrderAsc(totalRound.getId());

        tierRoundRepository.deleteAll(rounds);
        tierTotalRoundRepository.delete(totalRound);
        tierRepository.deleteById(tierId.intValue());
    }

    public void addRound(Long tierId, TierRoundRequest request) {

        validateRecruiterAccess();

        TierTotalRound totalRound =
                tierTotalRoundRepository
                        .findByTier_Id(tierId.intValue())
                        .orElseThrow(() -> new RuntimeException("Tier not found"));

        List<TierRound> existingRounds =
                tierRoundRepository
                        .findByTierTotalRound_IdOrderByRoundOrderAsc(totalRound.getId());

        for (TierRound tr : existingRounds) {
            if (tr.getDetailedRound().getId()
                    .equals(request.getDetailedRoundId())) {
                throw new RuntimeException("This round already exists in the tier");
            }
        }

        int nextOrder = totalRound.getTotalRounds() + 1;

        TierRound tierRound = new TierRound();
        tierRound.setTierTotalRound(totalRound);
        tierRound.setRoundOrder(nextOrder);

        DetailedRound detailedRound = new DetailedRound();
        detailedRound.setId(request.getDetailedRoundId());
        tierRound.setDetailedRound(detailedRound);

        tierRoundRepository.save(tierRound);

        totalRound.setTotalRounds(nextOrder);
        tierTotalRoundRepository.save(totalRound);
    }

    public void reorderRounds(Long tierId, RoundReorderRequest request) {

        validateRecruiterAccess();

        TierTotalRound totalRound =
                tierTotalRoundRepository
                        .findByTier_Id(tierId.intValue())
                        .orElseThrow(() -> new RuntimeException("Tier not found"));

        List<Integer> orderedIds = request.getRoundIdsInOrder();

        List<TierRound> rounds = new ArrayList<>();

        for (Integer id : orderedIds) {

            TierRound round =
                    tierRoundRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Round not found"));

            if (!round.getTierTotalRound().getId().equals(totalRound.getId())) {
                throw new RuntimeException("Round does not belong to this tier");
            }

            rounds.add(round);
        }

        for (int i = 0; i < rounds.size(); i++) {
            rounds.get(i).setRoundOrder(i + 1);
        }

        tierRoundRepository.saveAll(rounds);
    }

    public void deleteRoundFromTier(Long tierId, Long roundId) {

        validateRecruiterAccess();

        TierTotalRound totalRound =
                tierTotalRoundRepository
                        .findByTier_Id(tierId.intValue())
                        .orElseThrow(() -> new RuntimeException("Tier not found"));

        TierRound round =
                tierRoundRepository.findById(roundId.intValue())
                        .orElseThrow(() -> new RuntimeException("Round not found"));

        if (!round.getTierTotalRound().getId().equals(totalRound.getId())) {
            throw new RuntimeException("Round does not belong to this tier");
        }

        tierRoundRepository.delete(round);

        List<TierRound> remaining =
                tierRoundRepository
                        .findByTierTotalRound_IdOrderByRoundOrderAsc(totalRound.getId());

        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).setRoundOrder(i + 1);
        }

        tierRoundRepository.saveAll(remaining);

        totalRound.setTotalRounds(remaining.size());
        tierTotalRoundRepository.save(totalRound);
    }
}