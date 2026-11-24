package com.lifelink.request.repository;

import com.lifelink.request.model.BloodRequest;
import com.lifelink.request.model.BloodRequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BloodRequestItemRepository extends JpaRepository<BloodRequestItem, UUID> {

    List<BloodRequestItem> findByRequest(BloodRequest request);
}
