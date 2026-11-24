package com.lifelink.donor.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateDonorProfileRequest {

    @NotBlank(message = "Phone number is required")
    @Size(min = 7, max = 20)
    private String phone;

    @Pattern(regexp = "^(A|B|AB|O)?$", message = "Blood group must be A, B, AB, or O")
    private String bloodGroup;

    @Pattern(regexp = "^(POSITIVE|NEGATIVE)?$", message = "Rh factor must be POSITIVE or NEGATIVE")
    private String rhFactor;

    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String zipCode;

    public UpdateDonorProfileRequest() {
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getRhFactor() {
        return rhFactor;
    }

    public void setRhFactor(String rhFactor) {
        this.rhFactor = rhFactor;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
}
