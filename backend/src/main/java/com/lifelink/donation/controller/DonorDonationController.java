package com.lifelink.donation.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.donation.dto.DonationResponse;
import com.lifelink.donation.service.DonationService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/donors/me/donations")
@Tag(name = "Donor Donations", description = "Endpoints for donors to inspect their historical blood donation records")
@PreAuthorize("hasRole('DONOR')")
public class DonorDonationController {

    private final DonationService donationService;

    public DonorDonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @GetMapping
    @Operation(summary = "My Donation History", description = "Retrieves paginated history of successful blood donations made by the donor.")
    public ResponseEntity<ApiResponse<PageResponse<DonationResponse>>> getMyDonations(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 10, sort = "donationDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonationResponse> page = donationService.getDonorDonations(user, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }
}
