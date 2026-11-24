package com.lifelink.donor.repository;

import com.lifelink.donor.model.DonorProfile;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, UUID> {

    Optional<DonorProfile> findByUser(User user);

    Optional<DonorProfile> findByUserId(UUID userId);

    @Query("SELECT d FROM DonorProfile d WHERE " +
           "(:bloodGroup IS NULL OR d.bloodGroup = :bloodGroup) AND " +
           "(:status IS NULL OR d.eligibilityStatus = :status) AND " +
           "(:search IS NULL OR LOWER(d.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(d.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(d.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(d.city) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<DonorProfile> searchDonors(
            @Param("search") String search,
            @Param("bloodGroup") String bloodGroup,
            @Param("status") String status,
            Pageable pageable
    );
}
