package com.fitlog.bodyweight;

import com.fitlog.exception.ResourceNotFoundException;
import com.fitlog.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BodyWeightService {

    private final BodyWeightRepository bodyWeightRepository;
    private final UserRepository userRepository;

    public BodyWeightService(BodyWeightRepository bodyWeightRepository, UserRepository userRepository) {
        this.bodyWeightRepository = bodyWeightRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<BodyWeight> listForUser(Long userId) {
        return bodyWeightRepository.findAllByUserIdOrderByRecordedOnDesc(userId);
    }

    @Transactional(readOnly = true)
    public Optional<BodyWeight> latestForUser(Long userId) {
        return listForUser(userId).stream().findFirst();
    }

    @Transactional
    public BodyWeight add(Long userId, BodyWeightForm form) {
        BodyWeight entry = new BodyWeight(
                userRepository.getReferenceById(userId),
                form.getWeightKg(),
                form.getRecordedOn(),
                form.getNote());
        return bodyWeightRepository.save(entry);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        BodyWeight entry = bodyWeightRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Body weight entry not found"));
        bodyWeightRepository.delete(entry);
    }
}
