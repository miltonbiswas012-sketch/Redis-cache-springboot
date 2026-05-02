package com.example.rediscache.service;

import com.example.rediscache.config.CacheNames;
import com.example.rediscache.model.UpdateUserRequest;
import com.example.rediscache.model.UserProfile;
import com.example.rediscache.repository.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserProfileRepository userProfileRepository;
    private final AtomicInteger databaseReadCount = new AtomicInteger();

    public UserService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Cacheable(value = CacheNames.USERS, key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public UserProfile getUserById(Long id) {
        int count = databaseReadCount.incrementAndGet();
        log.info("Cache miss for user {}. Reading from database. databaseReadCount={}", id, count);

        return userProfileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    @CachePut(value = CacheNames.USERS, key = "#id")
    @Transactional
    public UserProfile updateUser(Long id, UpdateUserRequest request) {
        UserProfile user = userProfileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPlan(request.plan());

        return userProfileRepository.save(user);
    }

    @CacheEvict(value = CacheNames.USERS, key = "#id")
    @Transactional
    public void deleteUser(Long id) {
        if (!userProfileRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found: " + id);
        }

        userProfileRepository.deleteById(id);
    }

    @CacheEvict(value = CacheNames.USERS, allEntries = true)
    public void clearUserCache() {
        log.info("Cleared users cache");
    }

    public Map<String, Integer> cacheStats() {
        return Map.of("databaseReadCount", databaseReadCount.get());
    }
}
