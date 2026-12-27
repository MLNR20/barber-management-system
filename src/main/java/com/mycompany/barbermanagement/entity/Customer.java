package com.mycompany.barbermanagement.entity;

import java.time.LocalDate;
import javax.json.bind.annotation.JsonbProperty;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

@Entity
@Table(name = "customer")
public class Customer extends BaseEntity {

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /** Required for new customers; rows created before this field existed have none. */
    @Column(unique = true, length = 254)
    private String email;

    @Column(name = "phone_number", unique = true, length = 20)
    private String phoneNumber;

    @Column(name = "date_created", nullable = false)
    private LocalDate dateCreated;

    @Column(name = "date_updated", nullable = false)
    private LocalDate dateUpdated;

    /** null in a request means "not specified". */
    @JsonbProperty("isActive")
    @Column(name = "is_active", nullable = false)
    private Boolean active;

    @PrePersist
    void onCreate() {
        dateCreated = LocalDate.now();
        dateUpdated = dateCreated;
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    void onUpdate() {
        dateUpdated = LocalDate.now();
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public LocalDate getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDate dateCreated) { this.dateCreated = dateCreated; }
    public LocalDate getDateUpdated() { return dateUpdated; }
    public void setDateUpdated(LocalDate dateUpdated) { this.dateUpdated = dateUpdated; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
