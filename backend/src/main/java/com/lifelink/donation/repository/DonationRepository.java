package com.lifelink.donation.repository;

import com.lifelink.donation.model.Donation;
import com.lifelink.donor.model.DonorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DonationRepository extends JpaRepository<Donation, UUID> {

    Page<Donation> findByDonorOrderByDonationDateDesc(DonorProfile donor, Pageable pageable);

    boolean existsByScreeningId(UUID screeningId);
}
